import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { MockAccountService, mockUsernameTakenReason, mockWrongCredentialsReason } from '../adapters/mock-account-service';
import { accountService } from '../ports/account-service';
import { CurrentSession } from '../session/current-session';
import { registrationWith } from '../testing/registrations';
import { StartSession, missingCredentialsReason } from './start-session';

describe('StartSession', () => {
  let service: MockAccountService;
  let startSession: StartSession;
  let current: CurrentSession;

  beforeEach(() => {
    localStorage.clear();
    service = new MockAccountService();
    TestBed.configureTestingModule({ providers: [{ provide: accountService, useValue: service }] });
    startSession = TestBed.inject(StartSession);
    current = TestBed.inject(CurrentSession);
  });

  it('registers and starts the session of the new account', async () => {
    const session = await firstValueFrom(startSession.register(registrationWith({})));

    expect(session.playerId).toBe('ana');
    expect(current.session()).toEqual(session);
  });

  it('does not start a session when the registration fails', async () => {
    await firstValueFrom(service.register(registrationWith({})));

    await expect(firstValueFrom(startSession.register(registrationWith({})))).rejects.toThrow(mockUsernameTakenReason);
    expect(current.session()).toBeNull();
  });

  it('signs in ignoring spaces around the login', async () => {
    await firstValueFrom(service.register(registrationWith({})));

    const session = await firstValueFrom(startSession.signIn({ login: '  ana@correo.es ', password: '12345678' }));

    expect(current.session()).toEqual(session);
  });

  it('asks for the login and the password before trying', async () => {
    await expect(firstValueFrom(startSession.signIn({ login: '  ', password: '12345678' }))).rejects.toThrow(missingCredentialsReason);
    await expect(firstValueFrom(startSession.signIn({ login: 'ana', password: '' }))).rejects.toThrow(missingCredentialsReason);
  });

  it('keeps out whoever gives a wrong password', async () => {
    await firstValueFrom(service.register(registrationWith({})));

    await expect(firstValueFrom(startSession.signIn({ login: 'ana', password: 'otra' }))).rejects.toThrow(mockWrongCredentialsReason);
    expect(current.session()).toBeNull();
  });

  it('enters as a guest who can play', async () => {
    const session = await firstValueFrom(startSession.enterAsGuest());

    expect(session.accountId).toBeNull();
    expect(current.playerId()).toBe(session.playerId);
  });
});
