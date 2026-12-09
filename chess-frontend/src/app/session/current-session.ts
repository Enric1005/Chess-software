import { Injectable, computed, signal } from '@angular/core';
import { Session, hasExpired } from '../domain/session';

const storageKey = 'chess.session';

@Injectable({ providedIn: 'root' })
export class CurrentSession {
  private readonly current = signal(storedSession());

  readonly session = this.current.asReadonly();
  readonly playerId = computed(() => this.current()?.playerId ?? '');

  start(session: Session): void {
    this.current.set(session);
    localStorage.setItem(storageKey, JSON.stringify(session));
  }

  end(): void {
    this.current.set(null);
    localStorage.removeItem(storageKey);
  }
}

function storedSession(): Session | null {
  const stored = localStorage.getItem(storageKey);
  if (stored === null) return null;
  const session: Session = JSON.parse(stored);
  return hasExpired(session, Date.now()) ? null : session;
}
