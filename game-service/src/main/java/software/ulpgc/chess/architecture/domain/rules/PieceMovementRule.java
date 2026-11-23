package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.Map;

public class PieceMovementRule implements Rule {
    private final Map<Piece, PieceMovement> movements;

    public PieceMovementRule(Map<Piece, PieceMovement> movements) {
        this.movements = Map.copyOf(movements);
    }

    @Override
    public boolean check(Position position, Move move) {
        Piece piece = position.board().pieceAt(move.from());
        if (!movements.containsKey(piece)) return false;
        return movements.get(piece).allows(position, move);
    }

    @Override
    public String reason() {
        return "Esa pieza no puede moverse así";
    }
}
