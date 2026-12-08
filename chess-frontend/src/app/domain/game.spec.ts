import { gameWith } from '../testing/games';
import { colorOf, isFinished, isTurnOf, limitSecondsOf, opponentOf, remainingMillis, sideToMove } from './game';

describe('game', () => {
  const blackToMove = 'rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1';

  it('turns the chosen time into seconds', () => {
    expect(limitSecondsOf('3')).toBe(180);
    expect(limitSecondsOf('unlimited')).toBeNull();
  });

  it('reads whose turn it is from the position', () => {
    expect(sideToMove(gameWith({}))).toBe('white');
    expect(sideToMove(gameWith({ fen: blackToMove }))).toBe('black');
  });

  it('gives the turn only while the game is being played', () => {
    expect(isTurnOf(gameWith({}), 'white')).toBe(true);
    expect(isTurnOf(gameWith({}), 'black')).toBe(false);
    expect(isTurnOf(gameWith({ status: 'CHECKMATE' }), 'white')).toBe(false);
  });

  it('tells the color of each player and nothing for a spectator', () => {
    const game = gameWith({});

    expect(colorOf(game, 'ana')).toBe('white');
    expect(colorOf(game, 'luis')).toBe('black');
    expect(colorOf(game, 'eva')).toBeNull();
    expect(opponentOf('white')).toBe('black');
  });

  it('knows when the game is over', () => {
    expect(isFinished(gameWith({ status: 'WAITING' }))).toBe(false);
    expect(isFinished(gameWith({ status: 'IN_PROGRESS' }))).toBe(false);
    expect(isFinished(gameWith({ status: 'CHECKMATE' }))).toBe(true);
  });

  it('runs only the clock of the side to move', () => {
    const game = gameWith({});

    expect(remainingMillis(game, 'white', 2_000)).toBe(298_000);
    expect(remainingMillis(game, 'black', 2_000)).toBe(300_000);
  });

  it('never shows less than zero', () => {
    expect(remainingMillis(gameWith({}), 'white', 400_000)).toBe(0);
  });

  it('stops the clocks when the game is not being played', () => {
    expect(remainingMillis(gameWith({ status: 'CHECKMATE' }), 'white', 2_000)).toBe(300_000);
    expect(remainingMillis(gameWith({ status: 'WAITING' }), 'white', 2_000)).toBe(300_000);
  });
});
