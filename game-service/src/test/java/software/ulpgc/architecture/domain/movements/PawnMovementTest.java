package software.ulpgc.architecture.domain.movements;

import java.util.Set;
import java.util.Optional;
import software.ulpgc.architecture.domain.Positions;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.movements.PawnMovement;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class PawnMovementTest {
    private final PieceMovement movement = new PawnMovement();

    @Test
    void whitePawnAdvancesOneOrTwoFromTheStartRank() {
        assertThat(movement.allows(initial(), move("e2", "e3"))).isTrue();
        assertThat(movement.allows(initial(), move("e2", "e4"))).isTrue();
    }

    @Test
    void blackPawnAdvancesDownTheBoard() {
        Position position = with(Color.Black, Map.of(Square.of("d7"), Piece.BlackPawn));

        assertThat(movement.allows(position, move("d7", "d6"))).isTrue();
        assertThat(movement.allows(position, move("d7", "d5"))).isTrue();
        assertThat(movement.allows(position, move("d7", "d8"))).isFalse();
    }

    @Test
    void pawnCannotMoveBackwardsOrSideways() {
        Position position = with(Color.White, Map.of(Square.of("e4"), Piece.WhitePawn));

        assertThat(movement.allows(position, move("e4", "e3"))).isFalse();
        assertThat(movement.allows(position, move("e4", "f4"))).isFalse();
    }

    @Test
    void pawnAdvancesTwoOnlyFromTheStartRank() {
        Position position = with(Color.White, Map.of(Square.of("e3"), Piece.WhitePawn));

        assertThat(movement.allows(position, move("e3", "e5"))).isFalse();
    }

    @Test
    void pawnCannotAdvanceMoreThanTwo() {
        assertThat(movement.allows(initial(), move("e2", "e5"))).isFalse();
    }

    @Test
    void pieceInFrontBlocksSingleAndDoubleAdvance() {
        Position position = with(Color.White, Map.of(Square.of("e2"), Piece.WhitePawn, Square.of("e3"), Piece.BlackKnight));

        assertThat(movement.allows(position, move("e2", "e3"))).isFalse();
        assertThat(movement.allows(position, move("e2", "e4"))).isFalse();
    }

    @Test
    void pieceOnDestinationBlocksDoubleAdvance() {
        Position position = with(Color.White, Map.of(Square.of("e2"), Piece.WhitePawn, Square.of("e4"), Piece.BlackKnight));

        assertThat(movement.allows(position, move("e2", "e4"))).isFalse();
    }

    @Test
    void pawnCapturesDiagonallyForward() {
        Position position = with(Color.White, Map.of(
                Square.of("e4"), Piece.WhitePawn,
                Square.of("d5"), Piece.BlackPawn,
                Square.of("f5"), Piece.BlackKnight));

        assertThat(movement.allows(position, move("e4", "d5"))).isTrue();
        assertThat(movement.allows(position, move("e4", "f5"))).isTrue();
    }

    @Test
    void pawnCannotMoveDiagonallyToAnEmptySquare() {
        assertThat(movement.allows(initial(), move("e2", "d3"))).isFalse();
    }

    @Test
    void pawnCannotCaptureBackwards() {
        Position position = with(Color.White, Map.of(Square.of("e4"), Piece.WhitePawn, Square.of("d3"), Piece.BlackPawn));

        assertThat(movement.allows(position, move("e4", "d3"))).isFalse();
    }

    @Test
    void pawnOnTheEdgeCapturesOnlyInwards() {
        Position position = with(Color.White, Map.of(Square.of("a4"), Piece.WhitePawn, Square.of("b5"), Piece.BlackPawn));

        assertThat(movement.allows(position, move("a4", "b5"))).isTrue();
    }

    @Test
    void pawnCapturesEnPassantOnTheTargetSquare() {
        Position position = Positions.with(Color.White,
                Map.of(Square.of("e5"), Piece.WhitePawn, Square.of("d5"), Piece.BlackPawn),
                Set.of(), Optional.of(Square.of("d6")));

        assertThat(movement.allows(position, move("e5", "d6"))).isTrue();
        assertThat(movement.allows(position, move("e5", "f6"))).isFalse();
    }

    @Test
    void pawnCannotCaptureEnPassantWithoutTheTarget() {
        Position position = with(Color.White, Map.of(Square.of("e5"), Piece.WhitePawn, Square.of("d5"), Piece.BlackPawn));

        assertThat(movement.allows(position, move("e5", "d6"))).isFalse();
    }

    @Test
    void blackPawnCapturesEnPassantDownTheBoard() {
        Position position = Positions.with(Color.Black,
                Map.of(Square.of("d4"), Piece.BlackPawn, Square.of("e4"), Piece.WhitePawn),
                Set.of(), Optional.of(Square.of("e3")));

        assertThat(movement.allows(position, move("d4", "e3"))).isTrue();
    }
}
