import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { Credentials, Registration, Session } from '../domain/session';
import { AccountService } from '../ports/account-service';

export const mockWrongCredentialsReason = 'El usuario o la contraseña no son correctos';
export const mockUsernameTakenReason = 'Ese nombre de usuario ya está en uso';

interface MockAccount {
  readonly id: string;
  readonly registration: Registration;
}

@Injectable()
export class MockAccountService implements AccountService {
  private accounts: MockAccount[] = [];
  private openTokens: string[] = [];
  private createdCount = 0;

  register(registration: Registration): Observable<void> {
    if (this.accounts.some((account) => account.registration.username === registration.username)) {
      return throwError(() => new Error(mockUsernameTakenReason));
    }
    this.accounts = [...this.accounts, { id: `mock-account-${this.nextNumber()}`, registration }];
    return of(undefined);
  }

  signIn(credentials: Credentials): Observable<Session> {
    const account = this.accounts.find((candidate) => matches(candidate.registration, credentials));
    if (!account) return throwError(() => new Error(mockWrongCredentialsReason));
    return of(this.opened(account.id, playerOf(account.registration), account.registration.role));
  }

  enterAsGuest(): Observable<Session> {
    return of(this.opened(null, `invitado_${this.createdCount + 1}`, 'PLAYER'));
  }

  signOut(token: string): Observable<void> {
    this.openTokens = this.openTokens.filter((candidate) => candidate !== token);
    return of(undefined);
  }

  deleteAccount(accountId: string): Observable<void> {
    this.accounts = this.accounts.filter((account) => account.id !== accountId);
    return of(undefined);
  }

  isOpen(token: string): boolean {
    return this.openTokens.includes(token);
  }

  private opened(accountId: string | null, playerId: string | null, role: Session['role']): Session {
    const token = `mock-token-${this.nextNumber()}`;
    this.openTokens = [...this.openTokens, token];
    return { token, accountId, playerId, role, expiresAt: null };
  }

  private nextNumber(): number {
    this.createdCount++;
    return this.createdCount;
  }
}

function matches(registration: Registration, credentials: Credentials): boolean {
  const isOwner = credentials.login === registration.username || credentials.login === registration.email;
  return isOwner && credentials.password === registration.password;
}

function playerOf(registration: Registration): string | null {
  return registration.role === 'PLAYER' ? registration.username : null;
}
