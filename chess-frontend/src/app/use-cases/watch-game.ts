import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, scan, takeWhile } from 'rxjs';
import { Game, isFinished } from '../domain/game';
import { gameService } from '../ports/game-service';
import { poll } from './polling';

export const gameRefreshMillis = 1000;

export interface GameUpdate {
  readonly game: Game | null;
  readonly readAt: number;
  readonly failure: string | null;
}

export const noGameYet: GameUpdate = { game: null, readAt: 0, failure: null };

@Injectable({ providedIn: 'root' })
export class WatchGame {
  private readonly games = inject(gameService);

  watch(gameId: string, refreshes: Observable<void>): Observable<GameUpdate> {
    return poll(() => this.load(gameId), gameRefreshMillis, refreshes).pipe(
      scan(keepingLastGame, noGameYet),
      takeWhile(canStillChange, true),
    );
  }

  private load(gameId: string): Observable<GameUpdate> {
    return this.games.game(gameId).pipe(
      map((game) => ({ game, readAt: Date.now(), failure: null })),
      catchError((error: Error) => of({ ...noGameYet, failure: error.message })),
    );
  }
}

function keepingLastGame(previous: GameUpdate, latest: GameUpdate): GameUpdate {
  if (latest.game !== null) return latest;
  return { ...previous, failure: latest.failure };
}

function canStillChange(update: GameUpdate): boolean {
  return update.game === null || !isFinished(update.game);
}
