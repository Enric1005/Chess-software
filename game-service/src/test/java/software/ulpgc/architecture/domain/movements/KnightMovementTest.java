package software.ulpgc.architecture.domain.movements;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.movements.KnightMovement;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class KnightMovementTest {
    private final PieceMovement movement = new KnightMovement();
    private final Position centralKnight = with(Color.White, Map.of(Square.of("d4"), Piece.WhiteKnight));

    @Test
    void knightReachesTheEightLShapedSquares() {
        for (String destination : List.of("b3", "b5", "c2", "c6", "e2", "e6", "f3", "f5")) {
            assertThat(movement.allows(centralKnight, move("d4", destination))).as(destination).isTrue();
        }
    }

    @Test
    void knightRejectsStraightAndDiagonalMoves() {
        for (String destination : List.of("d5", "d6", "e4", "e5", "f6", "c3")) {
            assertThat(movement.allows(centralKnight, move("d4", destination))).as(destination).isFalse();
        }
    }

    @Test
    void knightJumpsOverPiecesFromTheInitialPosition() {
        assertThat(movement.allows(initial(), move("g1", "f3"))).isTrue();
        assertThat(movement.allows(initial(), move("b1", "c3"))).isTrue();
    }

    @Test
    void knightInTheCornerOnlyNeedsInboardSquares() {
        Position position = with(Color.White, Map.of(Square.of("a1"), Piece.WhiteKnight));

        assertThat(movement.allows(position, move("a1", "b3"))).isTrue();
        assertThat(movement.allows(position, move("a1", "c2"))).isTrue();
        assertThat(movement.allows(position, move("a1", "b2"))).isFalse();
    }
}
