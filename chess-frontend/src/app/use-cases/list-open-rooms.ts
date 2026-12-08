import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, scan } from 'rxjs';
import { Game } from '../domain/game';
import { gameService } from '../ports/game-service';
import { poll } from './polling';

export const roomsRefreshMillis = 3000;

export interface OpenRooms {
  readonly rooms: readonly Game[];
  readonly failure: string | null;
}

export const noRoomsYet: OpenRooms = { rooms: [], failure: null };

@Injectable({ providedIn: 'root' })
export class ListOpenRooms {
  private readonly games = inject(gameService);

  watch(refreshes: Observable<void>): Observable<OpenRooms> {
    return poll(() => this.load(), roomsRefreshMillis, refreshes).pipe(scan(keepingLastRooms, noRoomsYet));
  }

  private load(): Observable<OpenRooms> {
    return this.games.openRooms().pipe(
      map((rooms) => ({ rooms, failure: null })),
      catchError((error: Error) => of({ ...noRoomsYet, failure: error.message })),
    );
  }
}

function keepingLastRooms(previous: OpenRooms, latest: OpenRooms): OpenRooms {
  if (latest.failure === null) return latest;
  return { ...previous, failure: latest.failure };
}
