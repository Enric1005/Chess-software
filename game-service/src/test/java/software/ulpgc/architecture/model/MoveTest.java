package software.ulpgc.architecture.model;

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
}
