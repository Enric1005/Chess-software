package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;

public interface CheckDetector {
    boolean isInCheck(Position position, Color color);
}
