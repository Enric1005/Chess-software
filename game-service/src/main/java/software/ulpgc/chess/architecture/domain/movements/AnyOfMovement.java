package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class AnyOfMovement implements PieceMovement {
    private final List<PieceMovement> movements;

    public AnyOfMovement(List<PieceMovement> movements) {
        this.movements = List.copyOf(movements);
    }

    @Override
    public boolean allows(Position position, Move move) {
        for (PieceMovement movement : movements) {
            if (movement.allows(position, move)) return true;
        }
        return false;
    }
}
