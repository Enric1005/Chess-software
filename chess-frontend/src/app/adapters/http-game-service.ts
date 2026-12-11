import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, timeout } from 'rxjs';
import { Game, ListedStatus, Move, RoomOptions, TimeControl, roomNameOf } from '../domain/game';
import { GameService } from '../ports/game-service';
import { toReadableError } from './http-errors';

export const readTimeoutMillis = 5000;

@Injectable()
export class HttpGameService implements GameService {
  private readonly http = inject(HttpClient);
  private readonly gamesUrl = '/api/games';

  games(status: ListedStatus): Observable<Game[]> {
    const params = new HttpParams().set('status', status);
    return this.http.get<Game[]>(this.gamesUrl, { params }).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }

  createRoom(playerId: string, timeControl: TimeControl, room: RoomOptions): Observable<Game> {
    const params = roomParams(room).set('minutes', timeControl);
    return this.http.post<Game>(this.gamesUrl, null, { params }).pipe(catchError(toReadableError));
  }

  game(gameId: string): Observable<Game> {
    return this.http.get<Game>(this.gameUrl(gameId)).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }

  join(gameId: string): Observable<Game> {
    return this.action(gameId, 'join', null);
  }

  joinByCode(code: string): Observable<Game> {
    const params = new HttpParams().set('code', code);
    return this.http.post<Game>(`${this.gamesUrl}/join-by-code`, null, { params }).pipe(catchError(toReadableError));
  }

  move(gameId: string, playerId: string, move: Move): Observable<Game> {
    return this.action(gameId, 'moves', move);
  }

  resign(gameId: string): Observable<Game> {
    return this.action(gameId, 'resign', null);
  }

  closeRoom(gameId: string): Observable<Game> {
    return this.action(gameId, 'abandon', null);
  }

  claimTimeout(gameId: string): Observable<Game> {
    return this.action(gameId, 'claim-timeout', null);
  }

  private action(gameId: string, action: string, body: Move | null): Observable<Game> {
    const url = `${this.gameUrl(gameId)}/${action}`;
    return this.http.post<Game>(url, body).pipe(catchError(toReadableError));
  }

  private gameUrl(gameId: string): string {
    return `${this.gamesUrl}/${encodeURIComponent(gameId)}`;
  }
}

function roomParams(room: RoomOptions): HttpParams {
  const name = roomNameOf(room);
  const params = room.isPrivate ? new HttpParams().set('private', 'true') : new HttpParams();
  return name === null ? params : params.set('name', name);
}
