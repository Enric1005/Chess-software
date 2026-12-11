import { Observable, throwError } from 'rxjs';
import { GameService } from '../ports/game-service';

export function failingGameService(reason: string): GameService {
  const fail = (): Observable<never> => throwError(() => new Error(reason));
  return {
    games: fail,
    createRoom: fail,
    game: fail,
    join: fail,
    joinByCode: fail,
    move: fail,
    resign: fail,
    closeRoom: fail,
    claimTimeout: fail,
  };
}
