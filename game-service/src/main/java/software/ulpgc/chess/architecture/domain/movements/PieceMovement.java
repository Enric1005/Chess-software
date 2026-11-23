package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public interface PieceMovement {
    boolean allows(Position position, Move move);
}
