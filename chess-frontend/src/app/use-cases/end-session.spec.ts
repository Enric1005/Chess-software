import { TestBed } from '@angular/core/testing';
import { firstValueFrom, throwError } from 'rxjs';
import { MockAccountService, mockWrongCredentialsReason } from '../adapters/mock-account-service';
import { accountService } from '../ports/account-service';
import { CurrentSession } from '../session/current-session';
import { registrationWith } from '../testing/registrations';
import { EndSession, noAccountReason } from './end-session';

describe('EndSession', () => {
  let service: MockAccountService;
  let endSession: EndSession;
  let current: CurrentSession;

  beforeEach(() => {
    localStorage.clear();
    service = new MockAccountService();
    TestBed.configureTestingModule({ providers: [{ provide: accountService, useValue: service }] });
    endSession = TestBed.inject(EndSession);
    current = TestBed.inject(CurrentSession);
  });

  async function signedIn(): Promise<string> {
    await firstValueFrom(service.register(registrationWith({})));
    const session = await firstValueFrom(service.signIn({ login: 'ana', password: '12345678' }));
    current.start(session);
    return session.token;
  }

  it('signs out here and in the server', async () => {
    const token = await signedIn();

    await firstValueFrom(endSession.signOut());

    expect(current.session()).toBeNull();
    expect(service.isOpen(token)).toBe(false);
  });

  it('signs out here even when the server does not answer', async () => {
    await signedIn();
    vi.spyOn(service, 'signOut').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));

    await firstValueFrom(endSession.signOut());

    expect(current.session()).toBeNull();
  });

  it('deletes the account and closes its session', async () => {
    const token = await signedIn();

    await firstValueFrom(endSession.deleteAccount());

    expect(current.session()).toBeNull();
    expect(service.isOpen(token)).toBe(false);
    await expect(firstValueFrom(service.signIn({ login: 'ana', password: '12345678' }))).rejects.toThrow(mockWrongCredentialsReason);
  });

  it('keeps the session when the account cannot be deleted', async () => {
    await signedIn();
    vi.spyOn(service, 'deleteAccount').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));

    await expect(firstValueFrom(endSession.deleteAccount())).rejects.toThrow('Sin conexión');
    expect(current.session()).not.toBeNull();
  });

  it('tells a guest there is no account to delete', async () => {
    current.start(await firstValueFrom(service.enterAsGuest()));

    await expect(firstValueFrom(endSession.deleteAccount())).rejects.toThrow(noAccountReason);
  });
});
