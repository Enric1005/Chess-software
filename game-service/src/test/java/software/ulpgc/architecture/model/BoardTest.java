package software.ulpgc.architecture.model;

import software.ulpgc.chess.architecture.model.Board;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BoardTest {

    @Test
    void keepsADefensiveCopyOfItsPieces() {
        Map<Square, Piece> pieces = new HashMap<>();
        pieces.put(Square.of("e1"), Piece.WhiteKing);
        Board board = new Board(pieces);

        pieces.put(Square.of("e8"), Piece.BlackKing);

        assertThat(board.pieces()).hasSize(1);
    }

    @Test
    void movesAPieceToItsDestination() {
        Board board = Board.initial().move(Square.of("e2"), Square.of("e4"));

        assertThat(board.pieces())
                .doesNotContainKey(Square.of("e2"))
                .containsEntry(Square.of("e4"), Piece.WhitePawn)
                .hasSize(32);
    }

    @Test
    void capturesThePieceOnTheDestination() {
        Board board = new Board(Map.of(Square.of("d4"), Piece.WhiteQueen, Square.of("d8"), Piece.BlackQueen));

        Board after = board.move(Square.of("d4"), Square.of("d8"));

        assertThat(after.pieces()).containsExactly(Map.entry(Square.of("d8"), Piece.WhiteQueen));
    }

    @Test
    void tellsWhetherASquareIsOccupiedAndByWhichPiece() {
        Board board = Board.initial();

        assertThat(board.isOccupied(Square.of("e1"))).isTrue();
        assertThat(board.isOccupied(Square.of("e4"))).isFalse();
        assertThat(board.pieceAt(Square.of("e1"))).isEqualTo(Piece.WhiteKing);
    }

    @Test
    void removesThePieceOnASquare() {
        Board board = Board.initial().without(Square.of("e2"));

        assertThat(board.pieces()).doesNotContainKey(Square.of("e2")).hasSize(31);
    }

    @Test
    void placesAPieceReplacingWhateverWasThere() {
        Board board = Board.initial().placing(Square.of("e2"), Piece.WhiteQueen);

        assertThat(board.pieceAt(Square.of("e2"))).isEqualTo(Piece.WhiteQueen);
        assertThat(board.pieces()).hasSize(32);
    }
}
