package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.movements.KnightMovement;
import software.ulpgc.chess.architecture.domain.movements.PawnMovement;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;

class PieceMovementRuleTest {
    private final PieceMovement pawn = new PawnMovement();
    private final PieceMovement knight = new KnightMovement();
    private final Rule rule = new PieceMovementRule(Map.of(
            Piece.WhitePawn, pawn, Piece.BlackPawn, pawn,
            Piece.WhiteKnight, knight, Piece.BlackKnight, knight));

    @Test
    void delegatesToTheMovementOfTheMovingPiece() {
        assertThat(rule.check(initial(), move("e2", "e4"))).isTrue();
        assertThat(rule.check(initial(), move("g1", "f3"))).isTrue();
        assertThat(rule.check(initial(), move("g1", "g3"))).isFalse();
        assertThat(rule.check(initial(), move("e2", "e5"))).isFalse();
    }

    @Test
    void rejectsPiecesWithoutRegisteredMovement() {
        assertThat(rule.check(initial(), move("d1", "d3"))).isFalse();
    }

    @Test
    void usesTheGivenMovementForEachPiece() {
        Rule permissive = new PieceMovementRule(Map.of(Piece.WhiteQueen, (position, move) -> true));

        assertThat(permissive.check(initial(), move("d1", "h5"))).isTrue();
    }

    @Test
    void explainsTheViolation() {
        assertThat(rule.reason()).isEqualTo("Esa pieza no puede moverse así");
    }
}
