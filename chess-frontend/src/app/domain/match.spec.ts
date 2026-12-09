import { initialFen } from './board';
import { matchWith } from '../testing/matches';
import { colorIn, outcomeFor, positionsOf, winnerOf } from './match';

describe('Match', () => {
  it('knows the color of each player and of nobody else', () => {
    const match = matchWith({});

    expect(colorIn(match, 'ana')).toBe('white');
    expect(colorIn(match, 'luis')).toBe('black');
    expect(colorIn(match, 'eva')).toBeNull();
  });

  it('tells the winner from the result', () => {
    expect(winnerOf(matchWith({ result: 'WHITE_WINS' }))).toBe('white');
    expect(winnerOf(matchWith({ result: 'BLACK_WINS' }))).toBe('black');
    expect(winnerOf(matchWith({ result: 'DRAW' }))).toBeNull();
  });

  it('says whether each side won, lost or drew', () => {
    expect(outcomeFor(matchWith({ result: 'BLACK_WINS' }), 'black')).toBe('won');
    expect(outcomeFor(matchWith({ result: 'BLACK_WINS' }), 'white')).toBe('lost');
    expect(outcomeFor(matchWith({ result: 'DRAW' }), 'white')).toBe('drawn');
  });

  it('lists the positions from the start to the last move', () => {
    const match = matchWith({});

    const positions = positionsOf(match);

    expect(positions).toHaveLength(5);
    expect(positions[0]).toBe(initialFen);
    expect(positions[4]).toBe(match.moves[3].fenAfter);
  });
});
