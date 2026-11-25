package software.ulpgc.architecture.domain.movements;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.domain.movements.SlidingMovement;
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

class SlidingMovementTest {

    @Test
    void rookMovesAlongRanksAndFilesToTheEdge() {
        assertAllowed(SlidingMovement.rook(), alone(Piece.WhiteRook, "d4"), "d4", List.of("d8", "d1", "a4", "h4", "d5"), true);
        assertAllowed(SlidingMovement.rook(), alone(Piece.WhiteRook, "d4"), "d4", List.of("e5", "c3", "e6"), false);
    }

    @Test
    void bishopMovesAlongDiagonals() {
        assertAllowed(SlidingMovement.bishop(), alone(Piece.WhiteBishop, "d4"), "d4", List.of("a1", "h8", "a7", "g1", "e5"), true);
        assertAllowed(SlidingMovement.bishop(), alone(Piece.WhiteBishop, "d4"), "d4", List.of("d5", "e4", "e6"), false);
    }

    @Test
    void queenCombinesRookAndBishop() {
        assertAllowed(SlidingMovement.queen(), alone(Piece.WhiteQueen, "d4"), "d4", List.of("d8", "a4", "h8", "a1", "g1"), true);
        assertAllowed(SlidingMovement.queen(), alone(Piece.WhiteQueen, "d4"), "d4", List.of("e6", "f5", "b5"), false);
    }

    @Test
    void kingMovesOneSquareInAnyDirection() {
        assertAllowed(SlidingMovement.king(), alone(Piece.WhiteKing, "e4"), "e4", List.of("e5", "e3", "d4", "f4", "d5", "f5", "d3", "f3"), true);
        assertAllowed(SlidingMovement.king(), alone(Piece.WhiteKing, "e4"), "e4", List.of("e6", "g4", "g6", "f6"), false);
    }

    @Test
    void piecesInBetweenBlockThePath() {
        Position position = with(Color.White, Map.of(
                Square.of("a1"), Piece.WhiteRook,
                Square.of("a4"), Piece.BlackPawn,
                Square.of("c1"), Piece.WhiteBishop,
                Square.of("e3"), Piece.WhiteKnight));

        assertThat(SlidingMovement.rook().allows(position, move("a1", "a8"))).isFalse();
        assertThat(SlidingMovement.bishop().allows(position, move("c1", "g5"))).isFalse();
    }

    @Test
    void slidingPieceReachesTheFirstOccupiedSquareToCapture() {
        Position position = with(Color.White, Map.of(Square.of("a1"), Piece.WhiteRook, Square.of("a4"), Piece.BlackPawn));

        assertThat(SlidingMovement.rook().allows(position, move("a1", "a4"))).isTrue();
    }

    @Test
    void slidingPiecesAreBlockedInTheInitialPosition() {
        assertThat(SlidingMovement.rook().allows(initial(), move("a1", "a3"))).isFalse();
        assertThat(SlidingMovement.bishop().allows(initial(), move("c1", "e3"))).isFalse();
        assertThat(SlidingMovement.queen().allows(initial(), move("d1", "d3"))).isFalse();
    }

    @Test
    void kingInTheCornerMovesOnlyInsideTheBoard() {
        Position position = alone(Piece.BlackKing, "h8");

        assertThat(SlidingMovement.king().allows(position, move("h8", "g7"))).isTrue();
        assertThat(SlidingMovement.king().allows(position, move("h8", "h7"))).isTrue();
    }

    private static Position alone(Piece piece, String square) {
        return with(piece.color(), Map.of(Square.of(square), piece));
    }

    private static void assertAllowed(PieceMovement movement, Position position, String from, List<String> destinations, boolean expected) {
        for (String destination : destinations) {
            assertThat(movement.allows(position, move(from, destination))).as(from + "-" + destination).isEqualTo(expected);
        }
    }
}
