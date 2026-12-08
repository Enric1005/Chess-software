import { Piece, PieceType, files, ranksFromTop, squaresOf } from '../domain/board';

export function afterMove(fen: string, from: string, to: string, promotion?: PieceType): string {
  const placement = new Map<string, Piece>();
  for (const square of squaresOf(fen)) {
    if (square.piece) placement.set(square.name, square.piece);
  }
  const moving = placement.get(from);
  placement.delete(from);
  if (moving) placement.set(to, promotion ? { color: moving.color, type: promotion } : moving);
  const next = fen.split(' ')[1] === 'w' ? 'b' : 'w';
  return `${placementFen(placement)} ${next} - - 0 1`;
}

function placementFen(placement: Map<string, Piece>): string {
  const rows: string[] = [];
  for (const rank of ranksFromTop) {
    rows.push(rowFen(placement, rank));
  }
  return rows.join('/');
}

function rowFen(placement: Map<string, Piece>, rank: string): string {
  let row = '';
  let empty = 0;
  for (const file of files) {
    const piece = placement.get(`${file}${rank}`);
    if (!piece) empty++;
    else {
      row += (empty > 0 ? String(empty) : '') + symbolOf(piece);
      empty = 0;
    }
  }
  return row + (empty > 0 ? String(empty) : '');
}

function symbolOf(piece: Piece): string {
  return piece.color === 'white' ? piece.type : piece.type.toLowerCase();
}
