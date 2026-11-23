package software.ulpgc.architecture.model;

import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Board;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PositionTest {

    @Test
    void movesThePieceAndPassesTheTurn() {
        Position position = new Position(Board.initial(), stateWith(Color.White, 0, 1));

        Position after = position.after(move("g1", "f3"));

        assertThat(after.board().pieces())
                .doesNotContainKey(Square.of("g1"))
                .containsEntry(Square.of("f3"), Piece.WhiteKnight);
        assertThat(after.state().side()).isEqualTo(Color.Black);
    }

    @Test
    void incrementsHalfmoveClockOnQuietPieceMove() {
        Position position = new Position(Board.initial(), stateWith(Color.White, 4, 10));

        assertThat(position.after(move("g1", "f3")).state().halfmoveClock()).isEqualTo(5);
    }

    @Test
    void resetsHalfmoveClockOnPawnMove() {
        Position position = new Position(Board.initial(), stateWith(Color.White, 4, 10));

        assertThat(position.after(move("e2", "e4")).state().halfmoveClock()).isZero();
    }

    @Test
    void resetsHalfmoveClockOnCapture() {
        Board board = new Board(Map.of(Square.of("d1"), Piece.WhiteQueen, Square.of("d8"), Piece.BlackQueen));
        Position position = new Position(board, stateWith(Color.White, 4, 10));

        assertThat(position.after(move("d1", "d8")).state().halfmoveClock()).isZero();
    }

    @Test
    void incrementsFullmoveNumberAfterBlackMoves() {
        Position position = new Position(Board.initial(), stateWith(Color.Black, 0, 1));

        assertThat(position.after(move("g8", "f6")).state().fullmoveNumber()).isEqualTo(2);
    }

    private static State stateWith(Color side, int halfmoveClock, int fullmoveNumber) {
        return new State(side, Set.of(), Optional.empty(), halfmoveClock, fullmoveNumber);
    }

    private static Move move(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }
}
