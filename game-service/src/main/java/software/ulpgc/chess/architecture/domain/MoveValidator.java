package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;
import java.util.Optional;

public class MoveValidator {
    private final List<Rule> rules;

    public MoveValidator(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public Optional<String> firstViolation(Position position, Move move) {
        for (Rule rule : rules) {
            if (!rule.check(position, move)) return Optional.of(rule.reason());
        }
        return Optional.empty();
    }

    public boolean isValid(Position position, Move move) {
        return firstViolation(position, move).isEmpty();
    }
}
