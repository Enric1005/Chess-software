import { HttpClient, HttpErrorResponse, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, throwError, timeout } from 'rxjs';
import { Game, Move, TimeControl } from '../domain/game';
import { GameService } from '../ports/game-service';

export const unreachableServerReason = 'No se puede conectar con el servidor. Inténtalo de nuevo en un momento.';

export const readTimeoutMillis = 5000;

const firstServerErrorStatus = 500;

@Injectable()
export class HttpGameService implements GameService {
  private readonly http = inject(HttpClient);
  private readonly gamesUrl = '/api/games';

  openRooms(): Observable<Game[]> {
    const params = new HttpParams().set('status', 'WAITING');
    return this.http.get<Game[]>(this.gamesUrl, { params }).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }

  createRoom(playerId: string, timeControl: TimeControl): Observable<Game> {
    const params = new HttpParams().set('minutes', timeControl);
    return this.http.post<Game>(this.gamesUrl, null, { params, headers: playerHeader(playerId) }).pipe(catchError(toReadableError));
  }

  game(gameId: string): Observable<Game> {
    return this.http.get<Game>(this.gameUrl(gameId)).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }

  join(gameId: string, playerId: string): Observable<Game> {
    return this.action(gameId, 'join', playerId, null);
  }

  move(gameId: string, playerId: string, move: Move): Observable<Game> {
    return this.action(gameId, 'moves', playerId, move);
  }

  resign(gameId: string, playerId: string): Observable<Game> {
    return this.action(gameId, 'resign', playerId, null);
  }

  closeRoom(gameId: string, playerId: string): Observable<Game> {
    return this.action(gameId, 'abandon', playerId, null);
  }

  claimTimeout(gameId: string, playerId: string): Observable<Game> {
    return this.action(gameId, 'claim-timeout', playerId, null);
  }

  private action(gameId: string, action: string, playerId: string, body: Move | null): Observable<Game> {
    const url = `${this.gameUrl(gameId)}/${action}`;
    return this.http.post<Game>(url, body, { headers: playerHeader(playerId) }).pipe(catchError(toReadableError));
  }

  private gameUrl(gameId: string): string {
    return `${this.gamesUrl}/${encodeURIComponent(gameId)}`;
  }
}

function playerHeader(playerId: string): HttpHeaders {
  return new HttpHeaders().set('X-Player-Id', playerId);
}

function toReadableError(response: HttpErrorResponse): Observable<never> {
  return throwError(() => new Error(reasonOf(response)));
}

function reasonOf(response: HttpErrorResponse): string {
  if (response.status >= firstServerErrorStatus) return unreachableServerReason;
  if (typeof response.error === 'string' && response.error.length > 0) return response.error;
  return unreachableServerReason;
}
