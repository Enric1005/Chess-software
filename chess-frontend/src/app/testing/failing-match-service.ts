import { Observable, throwError } from 'rxjs';
import { MatchService } from '../ports/match-service';

export function failingMatchService(reason: string): MatchService {
  const fail = (): Observable<never> => throwError(() => new Error(reason));
  return { playerMatches: fail, match: fail };
}
