import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map } from 'rxjs';
import { Credentials, Registration, Session } from '../domain/session';
import { AccountService } from '../ports/account-service';
import { bearer } from '../session/authorization-interceptor';
import { toReadableError } from './http-errors';

@Injectable()
export class HttpAccountService implements AccountService {
  private readonly http = inject(HttpClient);

  register(registration: Registration): Observable<void> {
    return this.http.post('/api/accounts', registration).pipe(
      map(() => undefined),
      catchError(toReadableError),
    );
  }

  signIn(credentials: Credentials): Observable<Session> {
    return this.http.post<Session>('/api/sessions', credentials).pipe(catchError(toReadableError));
  }

  enterAsGuest(): Observable<Session> {
    return this.http.post<Session>('/api/guests', null).pipe(catchError(toReadableError));
  }

  signOut(token: string): Observable<void> {
    const headers = { Authorization: bearer(token) };
    return this.http.delete<void>(`/api/sessions/${encodeURIComponent(token)}`, { headers }).pipe(catchError(toReadableError));
  }

  deleteAccount(accountId: string): Observable<void> {
    return this.http.delete<void>(`/api/accounts/${encodeURIComponent(accountId)}`).pipe(catchError(toReadableError));
  }
}
