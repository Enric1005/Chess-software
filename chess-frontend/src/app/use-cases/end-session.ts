import { Injectable, inject } from '@angular/core';
import { Observable, catchError, of, switchMap, throwError } from 'rxjs';
import { accountService } from '../ports/account-service';
import { CurrentSession } from '../session/current-session';

export const noAccountReason = 'Los invitados no tienen una cuenta que borrar.';

@Injectable({ providedIn: 'root' })
export class EndSession {
  private readonly accounts = inject(accountService);
  private readonly current = inject(CurrentSession);

  signOut(): Observable<void> {
    const session = this.current.session();
    this.current.end();
    if (session === null) return of(undefined);
    return this.accounts.signOut(session.token).pipe(catchError(() => of(undefined)));
  }

  deleteAccount(): Observable<void> {
    const accountId = this.current.session()?.accountId ?? null;
    if (accountId === null) return throwError(() => new Error(noAccountReason));
    return this.accounts.deleteAccount(accountId).pipe(switchMap(() => this.signOut()));
  }
}
