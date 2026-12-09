import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of } from 'rxjs';
import { Match } from '../domain/match';
import { matchService } from '../ports/match-service';

export interface MatchReplay {
  readonly match: Match | null;
  readonly failure: string | null;
}

@Injectable({ providedIn: 'root' })
export class ReplayMatch {
  private readonly service = inject(matchService);

  load(gameId: string): Observable<MatchReplay> {
    return this.service.match(gameId).pipe(
      map((match) => ({ match, failure: null })),
      catchError((error: Error) => of({ match: null, failure: error.message })),
    );
  }
}
