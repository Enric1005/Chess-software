import { Color, Game, PromotionPiece, opponentOf, sideToMove } from '../../domain/game';

export const promotionNames: Record<PromotionPiece, string> = {
  Q: 'Dama',
  R: 'Torre',
  B: 'Alfil',
  N: 'Caballo',
};

export function statusText(game: Game, viewer: Color | null): string {
  switch (game.status) {
    case 'WAITING':
      return 'Esperando rival…';
    case 'IN_PROGRESS':
      return turnText(sideToMove(game), viewer);
    case 'CHECKMATE':
      return `Jaque mate: ${victoryText(game, viewer)}`;
    case 'TIMEOUT':
      return `Se acabó el tiempo de las ${colorName(sideToMove(game))}: ${victoryText(game, viewer)}`;
    case 'STALEMATE':
      return 'Tablas por ahogado.';
    case 'DRAW':
      return 'Tablas.';
    case 'RESIGNED':
      return 'Partida terminada por rendición.';
    case 'ABANDONED':
      return 'Sala cerrada sin jugar.';
  }
}

export function colorName(color: Color): string {
  return color === 'white' ? 'blancas' : 'negras';
}

export function playerName(game: Game, color: Color, viewer: Color | null): string {
  if (color === 'black' && game.blackPlayerId === null) return 'Esperando rival';
  if (viewer === null) return 'Jugador';
  return viewer === color ? 'Tú' : 'Rival';
}

function turnText(turn: Color, viewer: Color | null): string {
  if (viewer === null) return `Mueven las ${colorName(turn)}`;
  return viewer === turn ? 'Te toca mover' : 'Turno de tu rival';
}

function victoryText(game: Game, viewer: Color | null): string {
  const winner = opponentOf(sideToMove(game));
  return `ganan las ${colorName(winner)}.${resultFor(viewer, winner)}`;
}

function resultFor(viewer: Color | null, winner: Color): string {
  if (viewer === null) return '';
  return viewer === winner ? ' ¡Has ganado!' : ' Has perdido.';
}
