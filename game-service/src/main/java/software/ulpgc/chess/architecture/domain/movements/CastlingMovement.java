package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

public class CastlingMovement implements PieceMovement {
    private final CheckDetector checkDetector;

    public CastlingMovement(CheckDetector checkDetector) {
        this.checkDetector = checkDetector;
    }

    @Override
    public boolean allows(Position position, Move move) {
        Optional<CastlingRight> right = CastlingRight.matching(move);
        if (right.isEmpty()) return false;
        return isAvailable(position, right.get())
                && isPathEmpty(position.board(), right.get())
                && !isKingThreatened(position, move, right.get());
    }

    private boolean isAvailable(Position position, CastlingRight right) {
        return position.state().castlingRights().contains(right)
                && position.board().pieceAt(right.rookFrom()) == right.rook();
    }

    private boolean isPathEmpty(Board board, CastlingRight right) {
        for (Square square : right.squaresBetween()) {
            if (board.isOccupied(square)) return false;
        }
        return true;
    }

    private boolean isKingThreatened(Position position, Move move, CastlingRight right) {
        Color color = position.board().pieceAt(move.from()).color();
        if (checkDetector.isInCheck(position, color)) return true;
        for (Square square : right.kingPath()) {
            if (isAttackedWithKingOn(position, move.from(), square, color)) return true;
        }
        return false;
    }

    private boolean isAttackedWithKingOn(Position position, Square kingFrom, Square square, Color color) {
        Position kingMoved = new Position(position.board().move(kingFrom, square), position.state());
        return checkDetector.isInCheck(kingMoved, color);
    }
}
