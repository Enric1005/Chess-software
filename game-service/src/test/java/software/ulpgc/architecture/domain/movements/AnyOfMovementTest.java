package software.ulpgc.architecture.domain.movements;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.movements.AnyOfMovement;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;

class AnyOfMovementTest {
    private final PieceMovement allows = (position, move) -> true;
    private final PieceMovement rejects = (position, move) -> false;

    @Test
    void allowsWhenAnyMovementAllows() {
        assertThat(new AnyOfMovement(List.of(rejects, allows)).allows(initial(), move("e1", "g1"))).isTrue();
    }

    @Test
    void rejectsWhenEveryMovementRejects() {
        assertThat(new AnyOfMovement(List.of(rejects, rejects)).allows(initial(), move("e1", "g1"))).isFalse();
        assertThat(new AnyOfMovement(List.of()).allows(initial(), move("e1", "g1"))).isFalse();
    }
}
