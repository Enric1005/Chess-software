import { Injectable, signal } from '@angular/core';

const storageKey = 'chess.playerId';

@Injectable({ providedIn: 'root' })
export class PlayerIdentity {
  private readonly current = signal(sessionStorage.getItem(storageKey) ?? '');

  readonly playerId = this.current.asReadonly();

  change(playerId: string): void {
    this.current.set(playerId);
    sessionStorage.setItem(storageKey, playerId);
  }
}
