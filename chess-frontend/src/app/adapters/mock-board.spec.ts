import { pieceAt } from '../domain/board';
import { initialFen } from '../testing/games';
import { afterMove } from './mock-board';

describe('mock board', () => {
  it('moves a piece and gives the turn to the rival', () => {
    const fen = afterMove(initialFen, 'e2', 'e4');

    expect(fen).toBe('rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b - - 0 1');
  });

  it('crowns the pawn with the chosen piece', () => {
    const fen = afterMove('8/4P3/8/8/8/8/8/8 w - - 0 1', 'e7', 'e8', 'N');

    expect(pieceAt(fen, 'e8')).toEqual({ color: 'white', type: 'N' });
  });
});
