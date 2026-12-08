import { Injectable, inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { Game, TimeControl } from '../domain/game';
import { gameService } from '../ports/game-service';

export const missingPlayerReason = 'Escribe tu nombre de jugador antes de crear una sala.';

@Injectable({ providedIn: 'root' })
export class CreateRoom {
  private readonly games = inject(gameService);

  execute(playerId: string, timeControl: TimeControl): Observable<Game> {
    const player = playerId.trim();
    if (player.length === 0) return throwError(() => new Error(missingPlayerReason));
    return this.games.createRoom(player, timeControl);
  }
}
