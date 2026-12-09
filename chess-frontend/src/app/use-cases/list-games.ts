import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, scan } from 'rxjs';
import { Game, ListedStatus } from '../domain/game';
import { gameService } from '../ports/game-service';
import { poll } from './polling';

export const gamesRefreshMillis = 3000;

export interface GameList {
  readonly games: readonly Game[];
  readonly failure: string | null;
}

export const noGamesYet: GameList = { games: [], failure: null };

@Injectable({ providedIn: 'root' })
export class ListGames {
  private readonly service = inject(gameService);

  watch(status: ListedStatus, refreshes: Observable<void>): Observable<GameList> {
    return poll(() => this.load(status), gamesRefreshMillis, refreshes).pipe(scan(keepingLastGames, noGamesYet));
  }

  private load(status: ListedStatus): Observable<GameList> {
    return this.service.games(status).pipe(
      map((games) => ({ games, failure: null })),
      catchError((error: Error) => of({ ...noGamesYet, failure: error.message })),
    );
  }
}

function keepingLastGames(previous: GameList, latest: GameList): GameList {
  if (latest.failure === null) return latest;
  return { ...previous, failure: latest.failure };
}
