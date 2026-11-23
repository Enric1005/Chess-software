package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class KnightMovement implements PieceMovement {
    private static final int lShapeProduct = 2;

    @Override
    public boolean allows(Position position, Move move) {
        return Math.abs(move.fileStep() * move.rankStep()) == lShapeProduct;
    }
}
