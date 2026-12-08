import { gameWith } from '../../testing/games';
import { promotionNames, statusText } from './game-texts';

describe('game texts', () => {
  const whiteMated = 'rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3';

  it('tells each player whose turn it is', () => {
    const game = gameWith({});

    expect(statusText(game, 'white')).toBe('Te toca mover');
    expect(statusText(game, 'black')).toBe('Turno de tu rival');
    expect(statusText(game, null)).toBe('Mueven las blancas');
  });

  it('names the winner of a checkmate', () => {
    const game = gameWith({ status: 'CHECKMATE', fen: whiteMated });

    expect(statusText(game, 'black')).toBe('Jaque mate: ganan las negras. ¡Has ganado!');
    expect(statusText(game, 'white')).toBe('Jaque mate: ganan las negras. Has perdido.');
    expect(statusText(game, null)).toBe('Jaque mate: ganan las negras.');
  });

  it('blames the side to move when time runs out', () => {
    const game = gameWith({ status: 'TIMEOUT' });

    expect(statusText(game, 'black')).toBe('Se acabó el tiempo de las blancas: ganan las negras. ¡Has ganado!');
  });

  it('describes the other endings', () => {
    expect(statusText(gameWith({ status: 'WAITING' }), 'white')).toBe('Esperando rival…');
    expect(statusText(gameWith({ status: 'STALEMATE' }), 'white')).toBe('Tablas por ahogado.');
    expect(statusText(gameWith({ status: 'DRAW' }), 'white')).toBe('Tablas.');
    expect(statusText(gameWith({ status: 'RESIGNED' }), 'white')).toBe('Partida terminada por rendición.');
    expect(statusText(gameWith({ status: 'ABANDONED' }), 'white')).toBe('Sala cerrada sin jugar.');
  });

  it('names the pieces a pawn can become', () => {
    expect(promotionNames).toEqual({ Q: 'Dama', R: 'Torre', B: 'Alfil', N: 'Caballo' });
  });
});
