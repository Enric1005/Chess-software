package software.ulpgc.architecture.model.board;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

class SquareTest {

    @Test
    void parsesAlgebraicNotationAndIndicesAlike() {
        assertThat(Square.of("e4")).isEqualTo(Square.of(4, 3));
    }

    @Test
    void exposesZeroBasedIndices() {
        Square square = Square.of("h8");

        assertThat(square.fileIndex()).isEqualTo(7);
        assertThat(square.rankIndex()).isEqualTo(7);
        assertThat(Square.of("a1").fileIndex()).isZero();
    }

    @Test
    void writesItsAlgebraicNotation() {
        assertThat(Square.of(4, 3).notation()).isEqualTo("e4");
        assertThat(Square.of("h8").notation()).isEqualTo("h8");
    }
}
