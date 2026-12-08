import { Game } from '../domain/game';

export const initialFen = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';

export function gameWith(changes: Partial<Game>): Game {
  return {
    id: 'game-1',
    whitePlayerId: 'ana',
    blackPlayerId: 'luis',
    status: 'IN_PROGRESS',
    fen: initialFen,
    moves: [],
    clock: { limitSeconds: 300, whiteRemainingMillis: 300_000, blackRemainingMillis: 300_000, turnStartedAt: '2026-12-05T10:00:00Z' },
    version: 1,
    ...changes,
  };
}
