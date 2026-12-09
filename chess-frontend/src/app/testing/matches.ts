import { Match } from '../domain/match';

export function matchWith(changes: Partial<Match>): Match {
  return {
    gameId: 'game-1',
    whitePlayerId: 'ana',
    blackPlayerId: 'luis',
    result: 'BLACK_WINS',
    endReason: 'CHECKMATE',
    endedAt: '2026-12-09T19:38:31Z',
    moveCount: 4,
    moves: [
      { ply: 1, from: 'f2', to: 'f3', promotion: null, fenAfter: 'rnbqkbnr/pppppppp/8/8/8/5P2/PPPPP1PP/RNBQKBNR b KQkq - 0 1' },
      { ply: 2, from: 'e7', to: 'e5', promotion: null, fenAfter: 'rnbqkbnr/pppp1ppp/8/4p3/8/5P2/PPPPP1PP/RNBQKBNR w KQkq e6 0 2' },
      { ply: 3, from: 'g2', to: 'g4', promotion: null, fenAfter: 'rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq g3 0 2' },
      { ply: 4, from: 'd8', to: 'h4', promotion: null, fenAfter: 'rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3' },
    ],
    ...changes,
  };
}
