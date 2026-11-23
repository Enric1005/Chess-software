package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.NotCapturingOwnPieceRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class NotCapturingOwnPieceRuleTest {
    private final Rule rule = new NotCapturingOwnPieceRule();

    @Test
    void acceptsMoveToEmptySquare() {
        assertThat(rule.check(initial(), move("e2", "e4"))).isTrue();
    }

    @Test
    void acceptsCaptureOfOpponentPiece() {
        Map<Square, Piece> pieces = Map.of(Square.of("d1"), Piece.WhiteQueen, Square.of("d8"), Piece.BlackQueen);

        assertThat(rule.check(with(Color.White, pieces), move("d1", "d8"))).isTrue();
    }

    @Test
    void rejectsMoveOntoOwnPiece() {
        assertThat(rule.check(initial(), move("a1", "a2"))).isFalse();
    }

    @Test
    void rejectsBlackMoveOntoBlackPiece() {
        Map<Square, Piece> pieces = Map.of(Square.of("d8"), Piece.BlackQueen, Square.of("d7"), Piece.BlackPawn);

        assertThat(rule.check(with(Color.Black, pieces), move("d8", "d7"))).isFalse();
    }
}
