package software.ulpgc.infrastructure.adapters;

import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.PositionDeserializer;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class FenPositionDeserializerTest {

    @Test
    void combinesBoardAndStateFromTheSameFen() {
        Board board = new Board(Map.of(Square.of("e1"), Piece.WhiteKing));
        State state = new State(Color.Black, Set.of(), Optional.empty(), 2, 9);
        PositionDeserializer deserializer = new FenPositionDeserializer(fen -> board, fen -> state);

        assertThat(deserializer.deserialize("any fen")).isEqualTo(new Position(board, state));
    }

    @Test
    void deserializesInitialPositionWithFenAdapters() {
        PositionDeserializer deserializer = new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());

        Position position = deserializer.deserialize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        assertThat(position.board()).isEqualTo(Board.initial());
        assertThat(position.state().side()).isEqualTo(Color.White);
    }
}
