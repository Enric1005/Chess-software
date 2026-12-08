import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { Game, GameClock, GameStatus, Move, TimeControl, limitSecondsOf } from '../domain/game';
import { GameService } from '../ports/game-service';
import { afterMove } from './mock-board';

export const mockMissingGameReason = 'La partida no existe';

const initialFen = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';
const millisPerSecond = 1000;

@Injectable()
export class MockGameService implements GameService {
  private games: Game[] = [];
  private createdCount = 0;

  openRooms(): Observable<Game[]> {
    return of(this.games.filter((game) => game.status === 'WAITING'));
  }

  createRoom(playerId: string, timeControl: TimeControl): Observable<Game> {
    this.createdCount++;
    const game: Game = {
      id: `mock-game-${this.createdCount}`,
      whitePlayerId: playerId,
      blackPlayerId: null,
      status: 'WAITING',
      fen: initialFen,
      moves: [],
      clock: clockFor(timeControl),
      version: 0,
    };
    this.games = [game, ...this.games];
    return of(game);
  }

  game(gameId: string): Observable<Game> {
    const game = this.find(gameId);
    if (!game) return throwError(() => new Error(mockMissingGameReason));
    return of(game);
  }

  join(gameId: string, playerId: string): Observable<Game> {
    return this.change(gameId, (game) => ({ ...game, blackPlayerId: playerId, status: 'IN_PROGRESS' }));
  }

  move(gameId: string, playerId: string, move: Move): Observable<Game> {
    return this.change(gameId, (game) => ({
      ...game,
      fen: afterMove(game.fen, move.from, move.to, move.promotion),
      moves: [...game.moves, move],
    }));
  }

  resign(gameId: string): Observable<Game> {
    return this.change(gameId, (game) => ended(game, 'RESIGNED'));
  }

  closeRoom(gameId: string): Observable<Game> {
    return this.change(gameId, (game) => ended(game, 'ABANDONED'));
  }

  claimTimeout(gameId: string): Observable<Game> {
    return this.change(gameId, (game) => ended(game, 'TIMEOUT'));
  }

  private change(gameId: string, update: (game: Game) => Game): Observable<Game> {
    const game = this.find(gameId);
    if (!game) return throwError(() => new Error(mockMissingGameReason));
    const changed = { ...update(game), version: game.version + 1 };
    this.games = this.games.map((candidate) => (candidate.id === gameId ? changed : candidate));
    return of(changed);
  }

  private find(gameId: string): Game | undefined {
    return this.games.find((game) => game.id === gameId);
  }
}

function ended(game: Game, status: GameStatus): Game {
  return { ...game, status };
}

function clockFor(timeControl: TimeControl): GameClock {
  const limitSeconds = limitSecondsOf(timeControl);
  const limitMillis = (limitSeconds ?? 0) * millisPerSecond;
  return { limitSeconds, whiteRemainingMillis: limitMillis, blackRemainingMillis: limitMillis, turnStartedAt: null };
}
