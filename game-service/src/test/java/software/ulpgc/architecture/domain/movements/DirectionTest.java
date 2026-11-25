package software.ulpgc.architecture.domain.movements;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.movements.Direction;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

class DirectionTest {

    @Test
    void groupsStraightDiagonalAndAllDirections() {
        assertThat(Direction.straight()).hasSize(4).allMatch(direction -> direction.fileStep() * direction.rankStep() == 0);
        assertThat(Direction.diagonal()).hasSize(4).allMatch(direction -> Math.abs(direction.fileStep() * direction.rankStep()) == 1);
        assertThat(Direction.all()).hasSize(8).containsAll(Direction.straight()).containsAll(Direction.diagonal());
    }

    @Test
    void walksFromAnOriginSquare() {
        Direction northEast = new Direction(1, 1);

        assertThat(northEast.from(Square.of("c1"), 1)).isEqualTo(Square.of("d2"));
        assertThat(northEast.from(Square.of("c1"), 3)).isEqualTo(Square.of("f4"));
        assertThat(new Direction(-1, 0).from(Square.of("h5"), 7)).isEqualTo(Square.of("a5"));
    }
}
