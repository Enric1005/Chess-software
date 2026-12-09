import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, timeout } from 'rxjs';
import { Player } from '../domain/player';
import { PlayerService } from '../ports/player-service';
import { readTimeoutMillis } from './http-game-service';
import { toReadableError } from './http-errors';

@Injectable()
export class HttpPlayerService implements PlayerService {
  private readonly http = inject(HttpClient);

  player(playerId: string): Observable<Player> {
    const url = `/api/players/${encodeURIComponent(playerId)}`;
    return this.http.get<Player>(url).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }
}
