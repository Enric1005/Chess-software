package software.ulpgc.infrastructure.adapters;

import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.BoardDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class FenBoardDeserializerTest {
    private final BoardDeserializer deserializer = new FenBoardDeserializer();

    @Test
    void deserializesInitialBoard() {
        Board board = deserializer.deserialize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        assertThat(board).isEqualTo(Board.initial());
    }

    @Test
    void deserializesEmptyBoard() {
        Board board = deserializer.deserialize("8/8/8/8/8/8/8/8");

        assertThat(board.pieces()).isEmpty();
    }

    @Test
    void deserializesCustomPosition() {
        Board board = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 w - - 0 1");

        assertThat(board.pieces())
                .hasSize(2)
                .containsEntry(Square.of("e1"), Piece.WhiteKing)
                .containsEntry(Square.of("e8"), Piece.BlackKing);
    }

    @Test
    void ignoresFenMetadata() {
        Board board = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 b KQkq e3 5 12");

        assertThat(board.pieces())
                .hasSize(2)
                .containsEntry(Square.of("e1"), Piece.WhiteKing)
                .containsEntry(Square.of("e8"), Piece.BlackKing);
    }

    @Test
    void placesPiecesAfterEmptySquaresOnTheirFile() {
        Board board = deserializer.deserialize("8/8/8/8/3pP3/8/8/8");

        assertThat(board.pieces())
                .containsEntry(Square.of("d4"), Piece.BlackPawn)
                .containsEntry(Square.of("e4"), Piece.WhitePawn);
    }
}
