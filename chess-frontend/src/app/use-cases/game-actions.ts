import { Injectable, inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { Game, Move } from '../domain/game';
import { gameService } from '../ports/game-service';

export const unknownPlayerReason = 'Solo los jugadores pueden jugar. Entra con una cuenta de jugador o como invitado.';
export const missingCodeReason = 'Escribe el código de la sala';

@Injectable({ providedIn: 'root' })
export class GameActions {
  private readonly games = inject(gameService);

  join(gameId: string, playerId: string): Observable<Game> {
    return this.asPlayer(playerId, (player) => this.games.join(gameId, player));
  }

  joinByCode(code: string, playerId: string): Observable<Game> {
    const cleanCode = code.trim().toUpperCase();
    if (cleanCode.length === 0) return throwError(() => new Error(missingCodeReason));
    return this.asPlayer(playerId, (player) => this.games.joinByCode(cleanCode, player));
  }

  move(gameId: string, playerId: string, move: Move): Observable<Game> {
    return this.asPlayer(playerId, (player) => this.games.move(gameId, player, move));
  }

  resign(gameId: string, playerId: string): Observable<Game> {
    return this.asPlayer(playerId, (player) => this.games.resign(gameId, player));
  }

  closeRoom(gameId: string, playerId: string): Observable<Game> {
    return this.asPlayer(playerId, (player) => this.games.closeRoom(gameId, player));
  }

  claimTimeout(gameId: string, playerId: string): Observable<Game> {
    return this.asPlayer(playerId, (player) => this.games.claimTimeout(gameId, player));
  }

  private asPlayer(playerId: string, action: (player: string) => Observable<Game>): Observable<Game> {
    const player = playerId.trim();
    if (player.length === 0) return throwError(() => new Error(unknownPlayerReason));
    return action(player);
  }
}
