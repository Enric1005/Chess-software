package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class MoveValidator {
    private final Position position;

    public MoveValidator(Position position) {
        this.position = position;
    }

    private List<Rule> rule;
}
