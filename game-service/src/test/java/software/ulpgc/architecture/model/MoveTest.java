package software.ulpgc.architecture.model;

import java.util.Optional;
import software.ulpgc.chess.architecture.model.board.Piece;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

class MoveTest {

    @Test
    void measuresStepsTowardsTheDestination() {
        Move move = new Move(Square.of("b1"), Square.of("c3"));

        assertThat(move.fileStep()).isEqualTo(1);
        assertThat(move.rankStep()).isEqualTo(2);
    }

    @Test
    void stepsAreNegativeTowardsFileAAndRankOne() {
        Move move = new Move(Square.of("e7"), Square.of("c5"));

        assertThat(move.fileStep()).isEqualTo(-2);
        assertThat(move.rankStep()).isEqualTo(-2);
    }

    @Test
    void hasNoPromotionUnlessGiven() {
        assertThat(new Move(Square.of("e2"), Square.of("e4")).promotion()).isEmpty();
        assertThat(new Move(Square.of("a7"), Square.of("a8"), Optional.of(Piece.WhiteQueen)).promotion()).contains(Piece.WhiteQueen);
    }
}
