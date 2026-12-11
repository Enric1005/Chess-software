export type GameStatus =
  | 'WAITING'
  | 'IN_PROGRESS'
  | 'CHECKMATE'
  | 'STALEMATE'
  | 'DRAW'
  | 'RESIGNED'
  | 'ABANDONED'
  | 'TIMEOUT';

export type ListedStatus = 'WAITING' | 'IN_PROGRESS';

export type Color = 'white' | 'black';

export type TimeControl = '3' | '5' | '10' | '15' | 'unlimited';

export const timeControls: readonly TimeControl[] = ['3', '5', '10', '15', 'unlimited'];

const secondsPerMinute = 60;

export type PromotionPiece = 'Q' | 'R' | 'B' | 'N';

export const promotionPieces: readonly PromotionPiece[] = ['Q', 'R', 'B', 'N'];

export interface Move {
  readonly from: string;
  readonly to: string;
  readonly promotion?: PromotionPiece;
}

export interface GameClock {
  readonly limitSeconds: number | null;
  readonly whiteRemainingMillis: number;
  readonly blackRemainingMillis: number;
  readonly turnStartedAt: string | null;
}

export interface Game {
  readonly id: string;
  readonly whitePlayerId: string;
  readonly blackPlayerId: string | null;
  readonly status: GameStatus;
  readonly fen: string;
  readonly moves: readonly Move[];
  readonly clock: GameClock;
  readonly name: string | null;
  readonly code: string | null;
  readonly version: number;
}

export interface RoomOptions {
  readonly name: string;
  readonly isPrivate: boolean;
}

export const maxRoomNameLength = 30;

export const longRoomNameReason = `El nombre de la sala puede tener como mucho ${maxRoomNameLength} caracteres`;

export function roomNameOf(options: RoomOptions): string | null {
  const name = options.name.trim();
  return name.length === 0 ? null : name;
}

export function isRoomNameTooLong(options: RoomOptions): boolean {
  return [...(roomNameOf(options) ?? '')].length > maxRoomNameLength;
}

export function isPrivateRoomOf(game: Game, playerId: string): boolean {
  return game.status === 'WAITING' && game.code !== null && game.whitePlayerId === playerId;
}

export function limitSecondsOf(timeControl: TimeControl): number | null {
  if (timeControl === 'unlimited') return null;
  return Number(timeControl) * secondsPerMinute;
}

export function sideToMove(game: Game): Color {
  return game.fen.split(' ')[1] === 'b' ? 'black' : 'white';
}

export function colorOf(game: Game, playerId: string): Color | null {
  if (game.whitePlayerId === playerId) return 'white';
  if (game.blackPlayerId === playerId) return 'black';
  return null;
}

export function opponentOf(color: Color): Color {
  return color === 'white' ? 'black' : 'white';
}

export function isFinished(game: Game): boolean {
  return game.status !== 'WAITING' && game.status !== 'IN_PROGRESS';
}

export function isTurnOf(game: Game, color: Color): boolean {
  return game.status === 'IN_PROGRESS' && sideToMove(game) === color;
}

export function remainingMillis(game: Game, color: Color, millisSinceRead: number): number {
  const stored = color === 'white' ? game.clock.whiteRemainingMillis : game.clock.blackRemainingMillis;
  if (!isRunningFor(game, color)) return stored;
  return Math.max(0, stored - millisSinceRead);
}

function isRunningFor(game: Game, color: Color): boolean {
  return isTurnOf(game, color) && game.clock.limitSeconds !== null && game.clock.turnStartedAt !== null;
}
