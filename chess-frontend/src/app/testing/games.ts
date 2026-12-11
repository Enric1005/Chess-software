import { initialFen } from '../domain/board';
import { Game, RoomOptions } from '../domain/game';

export const publicRoom: RoomOptions = { name: '', isPrivate: false };

export function gameWith(changes: Partial<Game>): Game {
  return {
    id: 'game-1',
    whitePlayerId: 'ana',
    blackPlayerId: 'luis',
    status: 'IN_PROGRESS',
    fen: initialFen,
    moves: [],
    clock: { limitSeconds: 300, whiteRemainingMillis: 300_000, blackRemainingMillis: 300_000, turnStartedAt: '2026-12-05T10:00:00Z' },
    name: null,
    code: null,
    version: 1,
    ...changes,
  };
}
