import { initialFen } from './board';
import { Color } from './game';

export type MatchResult = 'WHITE_WINS' | 'BLACK_WINS' | 'DRAW';

export type EndReason = 'CHECKMATE' | 'STALEMATE' | 'DRAW' | 'RESIGNED' | 'TIMEOUT';

export type Outcome = 'won' | 'lost' | 'drawn';

export interface MatchSummary {
  readonly gameId: string;
  readonly whitePlayerId: string;
  readonly blackPlayerId: string;
  readonly result: MatchResult;
  readonly endReason: EndReason;
  readonly endedAt: string;
  readonly moveCount: number;
}

export interface MatchMove {
  readonly ply: number;
  readonly from: string;
  readonly to: string;
  readonly promotion: string | null;
  readonly fenAfter: string;
}

export interface Match extends MatchSummary {
  readonly moves: readonly MatchMove[];
}

export function colorIn(match: MatchSummary, playerId: string): Color | null {
  if (match.whitePlayerId === playerId) return 'white';
  if (match.blackPlayerId === playerId) return 'black';
  return null;
}

export function winnerOf(match: MatchSummary): Color | null {
  if (match.result === 'DRAW') return null;
  return match.result === 'WHITE_WINS' ? 'white' : 'black';
}

export function outcomeFor(match: MatchSummary, viewer: Color): Outcome {
  const winner = winnerOf(match);
  if (winner === null) return 'drawn';
  return winner === viewer ? 'won' : 'lost';
}

export function positionsOf(match: Match): string[] {
  return [initialFen, ...match.moves.map((move) => move.fenAfter)];
}
