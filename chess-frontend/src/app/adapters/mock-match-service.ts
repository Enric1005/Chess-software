import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { Match, MatchSummary } from '../domain/match';
import { MatchService } from '../ports/match-service';

export const mockMissingMatchReason = 'La partida no existe o todavía no ha terminado';

@Injectable()
export class MockMatchService implements MatchService {
  private stored: Match[] = [];

  archive(match: Match): void {
    this.stored = [match, ...this.stored];
  }

  playerMatches(playerId: string): Observable<MatchSummary[]> {
    const played = this.stored.filter((match) => match.whitePlayerId === playerId || match.blackPlayerId === playerId);
    return of(played.map(summaryOf));
  }

  match(gameId: string): Observable<Match> {
    const match = this.stored.find((candidate) => candidate.gameId === gameId);
    if (!match) return throwError(() => new Error(mockMissingMatchReason));
    return of(match);
  }
}

function summaryOf({ moves, ...summary }: Match): MatchSummary {
  return summary;
}
