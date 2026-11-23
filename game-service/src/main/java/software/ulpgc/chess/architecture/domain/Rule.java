package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public interface Rule {
    boolean check(Position position, Move move);

    String reason();
}
