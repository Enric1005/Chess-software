import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { authorization } from './authorization-interceptor';
import { CurrentSession } from './current-session';
import { signInPath } from './require-session';

describe('authorization', () => {
  let http: HttpClient;
  let server: HttpTestingController;
  let current: CurrentSession;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([authorization])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    server = TestBed.inject(HttpTestingController);
    current = TestBed.inject(CurrentSession);
  });

  afterEach(() => {
    server.verify();
    current.end();
  });

  function signIn(): void {
    current.start({ token: 'token-1', accountId: null, playerId: 'ana', role: 'PLAYER', expiresAt: null });
  }

  it('sends the token of the session with each request', async () => {
    signIn();
    const answer = firstValueFrom(http.get('/api/games'));

    const request = server.expectOne('/api/games');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-1');
    request.flush([]);

    await answer;
  });

  it('sends nothing without a session and keeps a token given by hand', async () => {
    const guest = firstValueFrom(http.post('/api/guests', null));
    const anonymous = server.expectOne('/api/guests');
    expect(anonymous.request.headers.has('Authorization')).toBe(false);
    anonymous.flush({});
    await guest;
    signIn();

    const signOut = firstValueFrom(http.delete('/api/sessions/token-0', { headers: { Authorization: 'Bearer token-0' } }));
    const byHand = server.expectOne('/api/sessions/token-0');
    expect(byHand.request.headers.get('Authorization')).toBe('Bearer token-0');
    byHand.flush(null);
    await signOut;
  });

  it('ends the session and asks to sign in again when the token is no longer valid', async () => {
    signIn();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    const answer = firstValueFrom(http.get('/api/games'));

    server.expectOne('/api/games').flush('Tu sesión ha caducado', { status: 401, statusText: 'Unauthorized' });

    await expect(answer).rejects.toBeTruthy();
    expect(current.session()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(signInPath);
  });

  it('keeps the session on other errors', async () => {
    signIn();
    const answer = firstValueFrom(http.post('/api/games', null));

    server.expectOne('/api/games').flush('Como espectador no puedes', { status: 403, statusText: 'Forbidden' });

    await expect(answer).rejects.toBeTruthy();
    expect(current.session()).not.toBeNull();
  });
});
