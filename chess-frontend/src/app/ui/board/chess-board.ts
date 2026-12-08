import { Component, computed, input, output, signal } from '@angular/core';
import { BoardSquare, Piece, squaresOf } from '../../domain/board';
import { Color, Move } from '../../domain/game';

const pieceSymbols: Record<string, string> = {
  whiteK: '♔', whiteQ: '♕', whiteR: '♖', whiteB: '♗', whiteN: '♘', whiteP: '♙',
  blackK: '♚', blackQ: '♛', blackR: '♜', blackB: '♝', blackN: '♞', blackP: '♟',
};

export interface MoveRequest {
  readonly from: string;
  readonly to: string;
}

@Component({
  selector: 'app-chess-board',
  templateUrl: './chess-board.html',
  styleUrl: './chess-board.css',
})
export class ChessBoard {
  readonly fen = input.required<string>();
  readonly orientation = input<Color>('white');
  readonly playerColor = input<Color | null>(null);
  readonly lastMove = input<Move | null>(null);
  readonly moveRequested = output<MoveRequest>();

  protected readonly selected = signal<string | null>(null);
  protected readonly squares = computed(() => this.orderedSquares());

  protected symbolOf(piece: Piece): string {
    return pieceSymbols[`${piece.color}${piece.type}`];
  }

  protected isHighlighted(square: BoardSquare): boolean {
    const last = this.lastMove();
    return last !== null && (last.from === square.name || last.to === square.name);
  }

  protected choose(square: BoardSquare): void {
    const from = this.selected();
    if (this.isOwn(square)) return this.selected.set(from === square.name ? null : square.name);
    if (from === null) return;
    this.selected.set(null);
    this.moveRequested.emit({ from, to: square.name });
  }

  private isOwn(square: BoardSquare): boolean {
    return this.playerColor() !== null && square.piece?.color === this.playerColor();
  }

  private orderedSquares(): BoardSquare[] {
    const squares = squaresOf(this.fen());
    return this.orientation() === 'white' ? squares : squares.reverse();
  }
}
