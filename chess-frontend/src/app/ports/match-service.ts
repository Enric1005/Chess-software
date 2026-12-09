import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Match, MatchSummary } from '../domain/match';

export interface MatchService {
  playerMatches(playerId: string): Observable<MatchSummary[]>;
  match(gameId: string): Observable<Match>;
}

export const matchService = new InjectionToken<MatchService>('MatchService');
