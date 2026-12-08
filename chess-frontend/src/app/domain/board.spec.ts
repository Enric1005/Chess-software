import { initialFen } from '../testing/games';
import { needsPromotion, pieceAt, squaresOf } from './board';

describe('board', () => {
  it('reads the 64 squares from the top rank, from a to h', () => {
    const squares = squaresOf(initialFen);

    expect(squares).toHaveLength(64);
    expect(squares[0]).toEqual({ name: 'a8', piece: { color: 'black', type: 'R' }, dark: false });
    expect(squares[63]).toEqual({ name: 'h1', piece: { color: 'white', type: 'R' }, dark: false });
    expect(squares[35].piece).toBeNull();
  });

  it('finds the piece on a square', () => {
    expect(pieceAt(initialFen, 'e1')).toEqual({ color: 'white', type: 'K' });
    expect(pieceAt(initialFen, 'e4')).toBeNull();
  });

  it('knows when a pawn reaches the last rank', () => {
    const fen = '8/4P3/8/8/8/8/3p4/8 w - - 0 1';

    expect(needsPromotion(fen, 'e7', 'e8')).toBe(true);
    expect(needsPromotion(fen, 'd2', 'd1')).toBe(true);
    expect(needsPromotion(initialFen, 'e2', 'e4')).toBe(false);
    expect(needsPromotion(initialFen, 'g1', 'f3')).toBe(false);
  });
});
