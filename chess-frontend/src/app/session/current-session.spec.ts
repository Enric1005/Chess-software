import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { Session } from '../domain/session';
import { CurrentSession } from './current-session';
import { requireSession } from './require-session';

describe('CurrentSession', () => {
  const guest: Session = { token: 't-1', accountId: null, playerId: 'guest-1', role: 'PLAYER', expiresAt: null };

  beforeEach(() => localStorage.clear());

  it('remembers the session after closing the page', () => {
    TestBed.inject(CurrentSession).start(guest);

    TestBed.resetTestingModule();

    expect(TestBed.inject(CurrentSession).session()).toEqual(guest);
    expect(TestBed.inject(CurrentSession).playerId()).toBe('guest-1');
  });

  it('forgets the session when it ends', () => {
    TestBed.inject(CurrentSession).start(guest);
    TestBed.inject(CurrentSession).end();

    TestBed.resetTestingModule();

    expect(TestBed.inject(CurrentSession).session()).toBeNull();
    expect(TestBed.inject(CurrentSession).playerId()).toBe('');
  });

  it('forgets an expired session', () => {
    TestBed.inject(CurrentSession).start({ ...guest, accountId: 'account-1', expiresAt: '2020-01-01T00:00:00Z' });

    TestBed.resetTestingModule();

    expect(TestBed.inject(CurrentSession).session()).toBeNull();
  });

  it('sends to the sign in page whoever has no session', () => {
    const allowed = TestBed.runInInjectionContext(() => requireSession({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));

    expect(TestBed.inject(Router).serializeUrl(allowed as UrlTree)).toBe('/sign-in');
  });

  it('lets in whoever has a session', () => {
    TestBed.inject(CurrentSession).start(guest);

    const allowed = TestBed.runInInjectionContext(() => requireSession({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));

    expect(allowed).toBe(true);
  });
});
