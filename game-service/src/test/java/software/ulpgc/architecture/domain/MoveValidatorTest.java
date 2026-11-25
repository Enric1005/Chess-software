package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.rules.NotCapturingOwnPieceRule;
import software.ulpgc.chess.architecture.domain.rules.OriginOccupiedRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;

class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator(List.of(
            new OriginOccupiedRule(),
            new TurnRule(),
            new NotCapturingOwnPieceRule()));

    @Test
    void acceptsMoveThatPassesEveryRule() {
        assertThat(validator.firstViolation(initial(), move("e2", "e4"))).isEmpty();
        assertThat(validator.isValid(initial(), move("e2", "e4"))).isTrue();
    }

    @Test
    void reportsEmptyOriginBeforeCheckingTheTurn() {
        assertThat(validator.firstViolation(initial(), move("e4", "e5"))).contains(new OriginOccupiedRule().reason());
    }

    @Test
    void reportsWrongTurn() {
        assertThat(validator.firstViolation(initial(), move("e7", "e5"))).contains(new TurnRule().reason());
        assertThat(validator.isValid(initial(), move("e7", "e5"))).isFalse();
    }

    @Test
    void reportsCaptureOfOwnPiece() {
        assertThat(validator.firstViolation(initial(), move("a1", "a2"))).contains(new NotCapturingOwnPieceRule().reason());
    }

    @Test
    void returnsTheReasonOfTheFirstFailingRuleInOrder() {
        MoveValidator validator = new MoveValidator(List.of(passing(), failing("first"), failing("second")));

        assertThat(validator.firstViolation(initial(), move("e2", "e4"))).contains("first");
    }

    @Test
    void acceptsEverythingWithoutRules() {
        assertThat(new MoveValidator(List.of()).isValid(initial(), move("e4", "e5"))).isTrue();
    }

    private static Rule passing() {
        return fixedRule(true, "never shown");
    }

    private static Rule failing(String reason) {
        return fixedRule(false, reason);
    }

    private static Rule fixedRule(boolean result, String reason) {
        return new Rule() {
            @Override
            public boolean check(Position position, Move move) {
                return result;
            }

            @Override
            public String reason() {
                return reason;
            }
        };
    }

    @Test
    void completeValidatorAcceptsLegalOpeningMoves() {
        MoveValidator complete = StandardRules.validator();

        assertThat(complete.isValid(initial(), move("e2", "e4"))).isTrue();
        assertThat(complete.isValid(initial(), move("g1", "f3"))).isTrue();
    }

    @Test
    void completeValidatorReportsEachKindOfViolation() {
        MoveValidator complete = StandardRules.validator();

        assertThat(complete.firstViolation(initial(), move("e4", "e5"))).contains(new OriginOccupiedRule().reason());
        assertThat(complete.firstViolation(initial(), move("e7", "e5"))).contains(new TurnRule().reason());
        assertThat(complete.firstViolation(initial(), move("a1", "a2"))).contains(new NotCapturingOwnPieceRule().reason());
        assertThat(complete.firstViolation(initial(), move("a1", "a3"))).contains(StandardRules.movementRule().reason());
    }

    @Test
    void completeValidatorRejectsMovingAPinnedPiece() {
        MoveValidator complete = StandardRules.validator();
        Position pinned = Positions.with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteBishop,
                Square.of("e8"), Piece.BlackRook));

        assertThat(complete.firstViolation(pinned, move("e2", "d3"))).contains(new KingSafetyRule((position, color) -> true).reason());
    }
}
