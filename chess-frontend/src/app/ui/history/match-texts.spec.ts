import { matchWith } from '../../testing/matches';
import { dateText, moveCountText, positionText, resultText, sideText } from './match-texts';

describe('match texts', () => {
  it('tells the player how the game went and why', () => {
    expect(resultText(matchWith({ result: 'BLACK_WINS', endReason: 'CHECKMATE' }), 'black')).toBe('Ganada por jaque mate');
    expect(resultText(matchWith({ result: 'BLACK_WINS', endReason: 'RESIGNED' }), 'white')).toBe('Perdida por rendición');
    expect(resultText(matchWith({ result: 'WHITE_WINS', endReason: 'TIMEOUT' }), 'white')).toBe('Ganada por tiempo');
    expect(resultText(matchWith({ result: 'DRAW', endReason: 'STALEMATE' }), 'white')).toBe('Tablas por ahogado');
    expect(resultText(matchWith({ result: 'DRAW', endReason: 'DRAW' }), 'black')).toBe('Tablas');
  });

  it('names the winning side to someone who did not play', () => {
    expect(resultText(matchWith({ result: 'WHITE_WINS', endReason: 'RESIGNED' }), null)).toBe('Ganan las blancas por rendición');
    expect(resultText(matchWith({ result: 'DRAW', endReason: 'STALEMATE' }), null)).toBe('Tablas por ahogado');
  });

  it('describes the side, the length and the day of the game', () => {
    expect(sideText('white')).toBe('Con blancas');
    expect(moveCountText(1)).toBe('1 jugada');
    expect(moveCountText(4)).toBe('4 jugadas');
    expect(dateText('2026-12-09T19:38:31Z')).toContain('2026');
  });

  it('says which move is on the board', () => {
    const moves = matchWith({}).moves;

    expect(positionText(moves, 0)).toBe('Posición inicial');
    expect(positionText(moves, 1)).toBe('Jugada 1 de 4: f2-f3');
    expect(positionText(moves, 4)).toBe('Jugada 4 de 4: d8-h4');
  });
});
