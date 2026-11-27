package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.PromotionRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class PromotionRuleTest {
    private final Rule rule = new PromotionRule();
    private final Position whitePawnOnSeventh = with(Color.White, Map.of(Square.of("a7"), Piece.WhitePawn));
    private final Position blackPawnOnSecond = with(Color.Black, Map.of(Square.of("h2"), Piece.BlackPawn));

    @Test
    void pawnReachingTheLastRankMustPromote() {
        assertThat(rule.check(whitePawnOnSeventh, move("a7", "a8"))).isFalse();
        assertThat(rule.check(whitePawnOnSeventh, promoting("a7", "a8", Piece.WhiteQueen))).isTrue();
        assertThat(rule.check(blackPawnOnSecond, promoting("h2", "h1", Piece.BlackKnight))).isTrue();
    }

    @Test
    void promotesOnlyToQueenRookBishopOrKnightOfItsColor() {
        assertThat(rule.check(whitePawnOnSeventh, promoting("a7", "a8", Piece.WhiteRook))).isTrue();
        assertThat(rule.check(whitePawnOnSeventh, promoting("a7", "a8", Piece.WhiteBishop))).isTrue();
        assertThat(rule.check(whitePawnOnSeventh, promoting("a7", "a8", Piece.WhiteKing))).isFalse();
        assertThat(rule.check(whitePawnOnSeventh, promoting("a7", "a8", Piece.WhitePawn))).isFalse();
        assertThat(rule.check(whitePawnOnSeventh, promoting("a7", "a8", Piece.BlackQueen))).isFalse();
    }

    @Test
    void otherMovesCannotCarryAPromotion() {
        assertThat(rule.check(initial(), move("e2", "e4"))).isTrue();
        assertThat(rule.check(initial(), promoting("e2", "e4", Piece.WhiteQueen))).isFalse();
        assertThat(rule.check(with(Color.White, Map.of(Square.of("a7"), Piece.WhiteRook)), move("a7", "a8"))).isTrue();
    }

    @Test
    void explainsTheViolation() {
        assertThat(rule.reason()).isEqualTo("Al llegar a la última fila el peón debe transformarse en dama, torre, alfil o caballo");
    }

    private static Move promoting(String from, String to, Piece piece) {
        return new Move(Square.of(from), Square.of(to), Optional.of(piece));
    }
}
