package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;

public interface Rule {
    boolean check(Move move);
}
