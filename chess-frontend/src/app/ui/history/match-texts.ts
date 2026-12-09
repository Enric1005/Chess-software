import { Color } from '../../domain/game';
import { EndReason, MatchMove, MatchSummary, Outcome, outcomeFor, winnerOf } from '../../domain/match';
import { colorName } from '../game/game-texts';

const outcomeNames: Record<Outcome, string> = {
  won: 'Ganada',
  lost: 'Perdida',
  drawn: 'Tablas',
};

const endReasonTexts: Record<EndReason, string> = {
  CHECKMATE: ' por jaque mate',
  STALEMATE: ' por ahogado',
  DRAW: '',
  RESIGNED: ' por rendición',
  TIMEOUT: ' por tiempo',
};

export function resultText(match: MatchSummary, viewer: Color | null): string {
  return `${outcomeName(match, viewer)}${endReasonTexts[match.endReason]}`;
}

export function sideText(viewer: Color): string {
  return `Con ${colorName(viewer)}`;
}

export function moveCountText(moveCount: number): string {
  return moveCount === 1 ? '1 jugada' : `${moveCount} jugadas`;
}

export function dateText(isoDate: string): string {
  return new Date(isoDate).toLocaleString('es-ES', { dateStyle: 'medium', timeStyle: 'short' });
}

export function positionText(moves: readonly MatchMove[], index: number): string {
  if (index === 0) return 'Posición inicial';
  const move = moves[index - 1];
  return `Jugada ${index} de ${moves.length}: ${move.from}-${move.to}`;
}

function outcomeName(match: MatchSummary, viewer: Color | null): string {
  if (viewer !== null) return outcomeNames[outcomeFor(match, viewer)];
  const winner = winnerOf(match);
  return winner === null ? 'Tablas' : `Ganan las ${colorName(winner)}`;
}
