import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of } from 'rxjs';
import { MatchSummary } from '../domain/match';
import { matchService } from '../ports/match-service';

export interface MatchList {
  readonly matches: readonly MatchSummary[];
  readonly failure: string | null;
}

export const noMatches: MatchList = { matches: [], failure: null };

@Injectable({ providedIn: 'root' })
export class ListMatches {
  private readonly service = inject(matchService);

  of(playerId: string): Observable<MatchList> {
    return this.service.playerMatches(playerId).pipe(
      map((matches) => ({ matches, failure: null })),
      catchError((error: Error) => of({ ...noMatches, failure: error.message })),
    );
  }
}
