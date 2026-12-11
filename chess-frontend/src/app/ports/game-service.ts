import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Game, ListedStatus, Move, RoomOptions, TimeControl } from '../domain/game';

export interface GameService {
  games(status: ListedStatus): Observable<Game[]>;
  createRoom(playerId: string, timeControl: TimeControl, room: RoomOptions): Observable<Game>;
  game(gameId: string): Observable<Game>;
  join(gameId: string, playerId: string): Observable<Game>;
  joinByCode(code: string, playerId: string): Observable<Game>;
  move(gameId: string, playerId: string, move: Move): Observable<Game>;
  resign(gameId: string, playerId: string): Observable<Game>;
  closeRoom(gameId: string, playerId: string): Observable<Game>;
  claimTimeout(gameId: string, playerId: string): Observable<Game>;
}

export const gameService = new InjectionToken<GameService>('GameService');
