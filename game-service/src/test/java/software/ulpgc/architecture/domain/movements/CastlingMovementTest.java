package software.ulpgc.architecture.domain.movements;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.domain.StandardRules;
import software.ulpgc.chess.architecture.domain.movements.CastlingMovement;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class CastlingMovementTest {
    private final PieceMovement movement = new CastlingMovement(StandardRules.checkDetector());

    @Test
    void whiteCastlesOnBothSidesWhenEverythingIsClear() {
        Position position = whiteReady(Map.of(), EnumSet.allOf(CastlingRight.class));

        assertThat(movement.allows(position, move("e1", "g1"))).isTrue();
        assertThat(movement.allows(position, move("e1", "c1"))).isTrue();
    }

    @Test
    void blackCastlesOnBothSidesWhenEverythingIsClear() {
        Position position = with(Color.Black, Map.of(
                Square.of("e8"), Piece.BlackKing,
                Square.of("h8"), Piece.BlackRook,
                Square.of("a8"), Piece.BlackRook), EnumSet.allOf(CastlingRight.class), Optional.empty());

        assertThat(movement.allows(position, move("e8", "g8"))).isTrue();
        assertThat(movement.allows(position, move("e8", "c8"))).isTrue();
    }

    @Test
    void rejectsKingMovesThatAreNotCastling() {
        Position position = whiteReady(Map.of(), EnumSet.allOf(CastlingRight.class));

        assertThat(movement.allows(position, move("e1", "f1"))).isFalse();
        assertThat(movement.allows(position, move("e1", "h1"))).isFalse();
    }

    @Test
    void needsTheCastlingRight() {
        Position position = whiteReady(Map.of(), Set.of(CastlingRight.WHITE_QUEEN_SIDE));

        assertThat(movement.allows(position, move("e1", "g1"))).isFalse();
        assertThat(movement.allows(position, move("e1", "c1"))).isTrue();
    }

    @Test
    void needsTheRookInItsCorner() {
        Position position = with(Color.White, Map.of(Square.of("e1"), Piece.WhiteKing), EnumSet.allOf(CastlingRight.class), Optional.empty());

        assertThat(movement.allows(position, move("e1", "g1"))).isFalse();
    }

    @Test
    void needsEmptySquaresBetweenKingAndRook() {
        Position position = whiteReady(Map.of(Square.of("b1"), Piece.WhiteKnight, Square.of("g1"), Piece.WhiteKnight), EnumSet.allOf(CastlingRight.class));

        assertThat(movement.allows(position, move("e1", "g1"))).isFalse();
        assertThat(movement.allows(position, move("e1", "c1"))).isFalse();
    }

    @Test
    void cannotCastleOutOfCheck() {
        Position position = whiteReady(Map.of(Square.of("e8"), Piece.BlackRook), EnumSet.allOf(CastlingRight.class));

        assertThat(movement.allows(position, move("e1", "g1"))).isFalse();
    }

    @Test
    void cannotCastleThroughOrIntoAnAttackedSquare() {
        Position throughF1 = whiteReady(Map.of(Square.of("f8"), Piece.BlackRook), EnumSet.allOf(CastlingRight.class));
        Position intoC1 = whiteReady(Map.of(Square.of("c8"), Piece.BlackRook), EnumSet.allOf(CastlingRight.class));

        assertThat(movement.allows(throughF1, move("e1", "g1"))).isFalse();
        assertThat(movement.allows(intoC1, move("e1", "c1"))).isFalse();
    }

    @Test
    void queenSideCastlingIgnoresAttacksOnB1() {
        Position position = whiteReady(Map.of(Square.of("b8"), Piece.BlackRook), EnumSet.allOf(CastlingRight.class));

        assertThat(movement.allows(position, move("e1", "c1"))).isTrue();
    }

    private static Position whiteReady(Map<Square, Piece> extra, Set<CastlingRight> rights) {
        Map<Square, Piece> pieces = new HashMap<>(extra);
        pieces.put(Square.of("e1"), Piece.WhiteKing);
        pieces.put(Square.of("h1"), Piece.WhiteRook);
        pieces.put(Square.of("a1"), Piece.WhiteRook);
        return with(Color.White, pieces, rights, Optional.empty());
    }
}
