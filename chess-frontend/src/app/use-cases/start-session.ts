import { Injectable, inject } from '@angular/core';
import { Observable, switchMap, tap, throwError } from 'rxjs';
import { Credentials, Registration, Session } from '../domain/session';
import { accountService } from '../ports/account-service';
import { CurrentSession } from '../session/current-session';

export const missingCredentialsReason = 'Escribe tu usuario o correo y tu contraseña.';

@Injectable({ providedIn: 'root' })
export class StartSession {
  private readonly accounts = inject(accountService);
  private readonly current = inject(CurrentSession);

  signIn(credentials: Credentials): Observable<Session> {
    const login = credentials.login.trim();
    if (login.length === 0 || credentials.password.length === 0) return throwError(() => new Error(missingCredentialsReason));
    return this.started(this.accounts.signIn({ login, password: credentials.password }));
  }

  register(registration: Registration): Observable<Session> {
    const credentials = { login: registration.username, password: registration.password };
    return this.accounts.register(registration).pipe(switchMap(() => this.signIn(credentials)));
  }

  enterAsGuest(): Observable<Session> {
    return this.started(this.accounts.enterAsGuest());
  }

  private started(request: Observable<Session>): Observable<Session> {
    return request.pipe(tap((session) => this.current.start(session)));
  }
}
