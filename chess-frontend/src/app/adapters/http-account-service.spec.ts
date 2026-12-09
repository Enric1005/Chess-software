import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { Registration, Session } from '../domain/session';
import { HttpAccountService } from './http-account-service';

describe('HttpAccountService', () => {
  const session: Session = { token: 'token-1', accountId: 'account-1', playerId: 'player-1', role: 'PLAYER', expiresAt: null };
  let service: HttpAccountService;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [HttpAccountService, provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(HttpAccountService);
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  it('sends the registration', async () => {
    const registration: Registration = {
      firstName: 'Ana',
      lastName: 'Pérez',
      birthDate: '2005-03-27',
      email: 'ana@correo.es',
      username: 'ana',
      password: '12345678',
      role: 'PLAYER',
    };
    const registered = firstValueFrom(service.register(registration));

    const request = server.expectOne('/api/accounts');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(registration);
    request.flush({ id: 'account-1', username: 'ana', role: 'PLAYER' }, { status: 201, statusText: 'Created' });

    await expect(registered).resolves.toBeUndefined();
  });

  it('signs in with the credentials', async () => {
    const signedIn = firstValueFrom(service.signIn({ login: 'ana', password: '12345678' }));

    const request = server.expectOne('/api/sessions');
    expect(request.request.body).toEqual({ login: 'ana', password: '12345678' });
    request.flush(session, { status: 201, statusText: 'Created' });

    expect(await signedIn).toEqual(session);
  });

  it('passes on why the sign in failed', async () => {
    const signedIn = firstValueFrom(service.signIn({ login: 'ana', password: 'mal' }));

    server.expectOne('/api/sessions').flush('El usuario o la contraseña no son correctos', { status: 401, statusText: 'Unauthorized' });

    await expect(signedIn).rejects.toThrow('El usuario o la contraseña no son correctos');
  });

  it('enters as a guest', async () => {
    const entered = firstValueFrom(service.enterAsGuest());

    const request = server.expectOne('/api/guests');
    expect(request.request.method).toBe('POST');
    request.flush({ ...session, accountId: null }, { status: 201, statusText: 'Created' });

    expect((await entered).accountId).toBeNull();
  });

  it('closes the session of the token', async () => {
    const signedOut = firstValueFrom(service.signOut('token-1'), { defaultValue: undefined });

    const request = server.expectOne('/api/sessions/token-1');
    expect(request.request.method).toBe('DELETE');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-1');
    request.flush(null, { status: 204, statusText: 'No Content' });

    await expect(signedOut).resolves.toBeNull();
  });

  it('deletes the account, leaving its owner to the token', async () => {
    const deleted = firstValueFrom(service.deleteAccount('account-1'), { defaultValue: undefined });

    const request = server.expectOne('/api/accounts/account-1');
    expect(request.request.method).toBe('DELETE');
    expect(request.request.headers.has('X-Account-Id')).toBe(false);
    request.flush(null, { status: 204, statusText: 'No Content' });

    await deleted;
  });
});
