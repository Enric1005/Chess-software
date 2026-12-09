import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, timeout } from 'rxjs';
import { Match, MatchSummary } from '../domain/match';
import { MatchService } from '../ports/match-service';
import { readTimeoutMillis } from './http-game-service';
import { toReadableError } from './http-errors';

@Injectable()
export class HttpMatchService implements MatchService {
  private readonly http = inject(HttpClient);
  private readonly matchesUrl = '/api/matches';

  playerMatches(playerId: string): Observable<MatchSummary[]> {
    const params = new HttpParams().set('playerId', playerId);
    return this.http.get<MatchSummary[]>(this.matchesUrl, { params }).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }

  match(gameId: string): Observable<Match> {
    const url = `${this.matchesUrl}/${encodeURIComponent(gameId)}`;
    return this.http.get<Match>(url).pipe(timeout(readTimeoutMillis), catchError(toReadableError));
  }
}
