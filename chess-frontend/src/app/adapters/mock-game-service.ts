import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { Game, GameClock, GameStatus, ListedStatus, Move, TimeControl, limitSecondsOf } from '../domain/game';
import { GameService } from '../ports/game-service';
import { afterMove } from './mock-board';

export const mockMissingGameReason = 'La partida no existe';

const initialFen = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';
const millisPerSecond = 1000;

@Injectable()
export class MockGameService implements GameService {
  private stored: Game[] = [];
  private createdCount = 0;

  games(status: ListedStatus): Observable<Game[]> {
    return of(this.stored.filter((game) => game.status === status));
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
    this.stored = [game, ...this.stored];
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
    this.stored = this.stored.map((candidate) => (candidate.id === gameId ? changed : candidate));
    return of(changed);
  }

  private find(gameId: string): Game | undefined {
    return this.stored.find((game) => game.id === gameId);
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
