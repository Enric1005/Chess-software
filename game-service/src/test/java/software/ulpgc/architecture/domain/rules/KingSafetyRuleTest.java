package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessRules;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class KingSafetyRuleTest {
    private final Rule rule = new KingSafetyRule(ChessRules.checkDetector());

    @Test
    void asksTheDetectorAboutThePositionAfterTheMove() {
        Rule alwaysInCheck = new KingSafetyRule((position, color) -> true);
        Rule neverInCheck = new KingSafetyRule((position, color) -> false);

        assertThat(alwaysInCheck.check(initial(), move("e2", "e4"))).isFalse();
        assertThat(neverInCheck.check(initial(), move("e2", "e4"))).isTrue();
    }

    @Test
    void pinnedPieceCannotLeaveThePinLine() {
        Position position = pinnedRook();

        assertThat(rule.check(position, move("e2", "d2"))).isFalse();
        assertThat(rule.check(position, move("e2", "e5"))).isTrue();
        assertThat(rule.check(position, move("e2", "e8"))).isTrue();
    }

    @Test
    void kingCannotStepIntoAnAttackedSquare() {
        Position position = with(Color.White, Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("d8"), Piece.BlackRook));

        assertThat(rule.check(position, move("e1", "d1"))).isFalse();
        assertThat(rule.check(position, move("e1", "f1"))).isTrue();
    }

    @Test
    void moveMustResolveAnExistingCheck() {
        Position position = with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("a2"), Piece.WhitePawn,
                Square.of("c3"), Piece.WhiteKnight,
                Square.of("e8"), Piece.BlackRook));

        assertThat(rule.check(position, move("a2", "a3"))).isFalse();
        assertThat(rule.check(position, move("c3", "e4"))).isTrue();
        assertThat(rule.check(position, move("e1", "d1"))).isTrue();
    }

    @Test
    void explainsTheViolation() {
        assertThat(rule.reason()).isEqualTo("Ese movimiento deja a tu rey en jaque");
    }

    private static Position pinnedRook() {
        return with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteRook,
                Square.of("e8"), Piece.BlackRook));
    }
}
