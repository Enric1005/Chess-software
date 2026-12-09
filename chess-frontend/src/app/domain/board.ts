import { Color } from './game';

export type PieceType = 'K' | 'Q' | 'R' | 'B' | 'N' | 'P';

export interface Piece {
  readonly color: Color;
  readonly type: PieceType;
}

export interface BoardSquare {
  readonly name: string;
  readonly piece: Piece | null;
  readonly dark: boolean;
}

export const initialFen = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';

export const files = 'abcdefgh';
export const ranksFromTop = '87654321';

export function squaresOf(fen: string): BoardSquare[] {
  const rows = fen.split(' ')[0].split('/');
  const squares: BoardSquare[] = [];
  for (let row = 0; row < rows.length; row++) {
    squares.push(...rowSquares(rows[row], row));
  }
  return squares;
}

export function pieceAt(fen: string, square: string): Piece | null {
  const found = squaresOf(fen).find((candidate) => candidate.name === square);
  return found?.piece ?? null;
}

export function needsPromotion(fen: string, from: string, to: string): boolean {
  const piece = pieceAt(fen, from);
  if (piece?.type !== 'P') return false;
  return to[1] === (piece.color === 'white' ? '8' : '1');
}

function rowSquares(row: string, rowIndex: number): BoardSquare[] {
  const squares: BoardSquare[] = [];
  for (const symbol of row) {
    if (isDigit(symbol)) squares.push(...emptySquares(Number(symbol), rowIndex, squares.length));
    else squares.push(square(rowIndex, squares.length, pieceOf(symbol)));
  }
  return squares;
}

function emptySquares(count: number, rowIndex: number, firstColumn: number): BoardSquare[] {
  const squares: BoardSquare[] = [];
  for (let offset = 0; offset < count; offset++) {
    squares.push(square(rowIndex, firstColumn + offset, null));
  }
  return squares;
}

function square(rowIndex: number, column: number, piece: Piece | null): BoardSquare {
  return { name: `${files[column]}${ranksFromTop[rowIndex]}`, piece, dark: (rowIndex + column) % 2 === 1 };
}

function pieceOf(symbol: string): Piece {
  const color: Color = symbol === symbol.toUpperCase() ? 'white' : 'black';
  return { color, type: symbol.toUpperCase() as PieceType };
}

function isDigit(symbol: string): boolean {
  return symbol >= '1' && symbol <= '8';
}
