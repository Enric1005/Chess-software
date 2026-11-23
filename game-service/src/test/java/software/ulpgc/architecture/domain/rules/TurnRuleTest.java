package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class TurnRuleTest {
    private final Rule rule = new TurnRule();

    @Test
    void acceptsWhitePieceOnWhiteTurn() {
        assertThat(rule.check(initial(), move("g1", "f3"))).isTrue();
    }

    @Test
    void rejectsBlackPieceOnWhiteTurn() {
        assertThat(rule.check(initial(), move("g8", "f6"))).isFalse();
    }

    @Test
    void acceptsBlackPieceOnBlackTurn() {
        assertThat(rule.check(with(Color.Black, Map.of(Square.of("e7"), Piece.BlackPawn)), move("e7", "e5"))).isTrue();
    }

    @Test
    void rejectsWhitePieceOnBlackTurn() {
        assertThat(rule.check(with(Color.Black, Map.of(Square.of("e2"), Piece.WhitePawn)), move("e2", "e4"))).isFalse();
    }
}
