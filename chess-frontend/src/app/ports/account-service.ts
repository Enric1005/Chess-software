import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Credentials, Registration, Session } from '../domain/session';

export interface AccountService {
  register(registration: Registration): Observable<void>;
  signIn(credentials: Credentials): Observable<Session>;
  enterAsGuest(): Observable<Session>;
  signOut(token: string): Observable<void>;
  deleteAccount(accountId: string): Observable<void>;
}

export const accountService = new InjectionToken<AccountService>('AccountService');
