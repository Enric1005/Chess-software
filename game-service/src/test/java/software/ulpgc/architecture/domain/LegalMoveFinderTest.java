package software.ulpgc.architecture.domain;

import software.ulpgc.chess.architecture.domain.ChessRules;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.LegalMoveFinder;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class LegalMoveFinderTest {
    private final LegalMoveFinder finder = new LegalMoveFinder(ChessRules.validator());

    @Test
    void findsTheTwentyOpeningMoves() {
        List<Move> moves = finder.legalMoves(initial());

        assertThat(moves).hasSize(20).contains(move("e2", "e4"), move("g1", "f3")).doesNotContain(move("e7", "e5"));
    }

    @Test
    void offersTheFourPromotionsWhenAPawnReachesTheLastRank() {
        Position position = with(Color.White, Map.of(
                Square.of("a7"), Piece.WhitePawn,
                Square.of("h1"), Piece.WhiteKing,
                Square.of("h8"), Piece.BlackKing));

        List<Move> pawnMoves = movesFrom(finder.legalMoves(position), "a7");

        assertThat(pawnMoves).containsExactlyInAnyOrder(
                promoting(Piece.WhiteQueen), promoting(Piece.WhiteRook),
                promoting(Piece.WhiteBishop), promoting(Piece.WhiteKnight));
    }

    @Test
    void leavesOutMovesThatExposeTheKing() {
        Position position = with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteKnight,
                Square.of("e8"), Piece.BlackRook,
                Square.of("a8"), Piece.BlackKing));

        assertThat(movesFrom(finder.legalMoves(position), "e2")).isEmpty();
    }

    private static List<Move> movesFrom(List<Move> moves, String origin) {
        List<Move> selected = new ArrayList<>();
        for (Move move : moves) {
            if (move.from().equals(Square.of(origin))) selected.add(move);
        }
        return selected;
    }

    private static Move promoting(Piece piece) {
        return new Move(Square.of("a7"), Square.of("a8"), Optional.of(piece));
    }
}
