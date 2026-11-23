package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

public class PawnMovement implements PieceMovement {
    private static final int whiteStartRank = 1;
    private static final int blackStartRank = 6;

    @Override
    public boolean allows(Position position, Move move) {
        Board board = position.board();
        Color color = board.pieceAt(move.from()).color();
        return isSingleAdvance(board, move, color)
                || isDoubleAdvance(board, move, color)
                || isDiagonalCapture(board, move, color);
    }

    private boolean isSingleAdvance(Board board, Move move, Color color) {
        return move.fileStep() == 0
                && move.rankStep() == directionOf(color)
                && !board.isOccupied(move.to());
    }

    private boolean isDoubleAdvance(Board board, Move move, Color color) {
        return move.fileStep() == 0
                && move.rankStep() == 2 * directionOf(color)
                && move.from().rankIndex() == startRankOf(color)
                && !board.isOccupied(squareInFront(move.from(), color))
                && !board.isOccupied(move.to());
    }

    private boolean isDiagonalCapture(Board board, Move move, Color color) {
        return Math.abs(move.fileStep()) == 1
                && move.rankStep() == directionOf(color)
                && board.isOccupied(move.to());
    }

    private int directionOf(Color color) {
        return color == Color.White ? 1 : -1;
    }

    private int startRankOf(Color color) {
        return color == Color.White ? whiteStartRank : blackStartRank;
    }

    private Square squareInFront(Square square, Color color) {
        return Square.of(square.fileIndex(), square.rankIndex() + directionOf(color));
    }
}
