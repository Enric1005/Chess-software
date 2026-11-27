package software.ulpgc.architecture.model;

import java.util.HashMap;
import java.util.EnumSet;
import software.ulpgc.chess.architecture.model.CastlingRight;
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

    @Test
    void kingSideCastlingAlsoMovesTheRookAndRemovesBothWhiteRights() {
        Position position = castlingReady(Color.White);

        Position after = position.after(move("e1", "g1"));

        assertThat(after.board().pieces())
                .containsEntry(Square.of("g1"), Piece.WhiteKing)
                .containsEntry(Square.of("f1"), Piece.WhiteRook)
                .doesNotContainKeys(Square.of("e1"), Square.of("h1"));
        assertThat(after.state().castlingRights()).containsExactlyInAnyOrder(CastlingRight.BLACK_KING_SIDE, CastlingRight.BLACK_QUEEN_SIDE);
    }

    @Test
    void queenSideCastlingMovesTheRookToD8() {
        Position after = castlingReady(Color.Black).after(move("e8", "c8"));

        assertThat(after.board().pieces())
                .containsEntry(Square.of("c8"), Piece.BlackKing)
                .containsEntry(Square.of("d8"), Piece.BlackRook)
                .doesNotContainKey(Square.of("a8"));
    }

    @Test
    void movingARookRemovesOnlyItsSideRight() {
        Position after = castlingReady(Color.White).after(move("a1", "a4"));

        assertThat(after.state().castlingRights()).doesNotContain(CastlingRight.WHITE_QUEEN_SIDE).contains(CastlingRight.WHITE_KING_SIDE);
    }

    @Test
    void capturingARookInItsCornerRemovesTheOpponentRight() {
        Map<Square, Piece> pieces = new HashMap<>(castlingReady(Color.White).board().pieces());
        pieces.put(Square.of("b7"), Piece.WhiteBishop);
        Position position = new Position(new Board(pieces), castlingReady(Color.White).state());

        Position after = position.after(move("b7", "h1"));

        assertThat(after.state().castlingRights()).doesNotContain(CastlingRight.WHITE_KING_SIDE);
    }

    @Test
    void doubleAdvanceSetsTheEnPassantTargetBehindThePawn() {
        assertThat(new Position(Board.initial(), stateWith(Color.White, 0, 1)).after(move("e2", "e4")).state().enPassantTarget())
                .contains(Square.of("e3"));
        assertThat(new Position(Board.initial(), stateWith(Color.Black, 0, 1)).after(move("d7", "d5")).state().enPassantTarget())
                .contains(Square.of("d6"));
    }

    @Test
    void anyOtherMoveClearsTheEnPassantTarget() {
        Position position = new Position(Board.initial(), new State(Color.White, Set.of(), Optional.of(Square.of("d6")), 0, 1));

        assertThat(position.after(move("e2", "e3")).state().enPassantTarget()).isEmpty();
    }

    @Test
    void enPassantCaptureRemovesThePawnThatPassed() {
        Board board = new Board(Map.of(Square.of("e5"), Piece.WhitePawn, Square.of("d5"), Piece.BlackPawn));
        Position position = new Position(board, new State(Color.White, Set.of(), Optional.of(Square.of("d6")), 3, 10));

        Position after = position.after(move("e5", "d6"));

        assertThat(after.board().pieces()).containsExactly(Map.entry(Square.of("d6"), Piece.WhitePawn));
        assertThat(after.state().halfmoveClock()).isZero();
    }

    private static Position castlingReady(Color side) {
        Board board = new Board(Map.of(
                Square.of("e1"), Piece.WhiteKing, Square.of("h1"), Piece.WhiteRook, Square.of("a1"), Piece.WhiteRook,
                Square.of("e8"), Piece.BlackKing, Square.of("h8"), Piece.BlackRook, Square.of("a8"), Piece.BlackRook));
        return new Position(board, new State(side, EnumSet.allOf(CastlingRight.class), Optional.empty(), 0, 1));
    }

    @Test
    void promotionReplacesThePawnWithTheChosenPiece() {
        Board board = new Board(Map.of(Square.of("b7"), Piece.WhitePawn, Square.of("a8"), Piece.BlackRook));
        Position position = new Position(board, stateWith(Color.White, 5, 30));

        Position after = position.after(new Move(Square.of("b7"), Square.of("a8"), Optional.of(Piece.WhiteKnight)));

        assertThat(after.board().pieces()).containsExactly(Map.entry(Square.of("a8"), Piece.WhiteKnight));
        assertThat(after.state().halfmoveClock()).isZero();
    }

    @Test
    void initialPositionCombinesTheInitialBoardAndState() {
        assertThat(Position.initial()).isEqualTo(new Position(Board.initial(), State.initial()));
    }
}
