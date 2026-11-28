package software.ulpgc.architecture.domain;

import software.ulpgc.chess.architecture.domain.ChessRules;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.LegalMoveFinder;
import software.ulpgc.chess.architecture.domain.StatusEvaluator;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;
import static software.ulpgc.architecture.domain.Positions.with;

class StatusEvaluatorTest {
    private final StatusEvaluator evaluator = new StatusEvaluator(
            new LegalMoveFinder(ChessRules.validator()), ChessRules.checkDetector());

    @Test
    void initialPositionIsInProgress() {
        assertThat(evaluator.evaluate(initial())).isEqualTo(GameStatus.IN_PROGRESS);
    }

    @Test
    void foolsMateIsCheckmate() {
        Position position = initial()
                .after(move("f2", "f3"))
                .after(move("e7", "e5"))
                .after(move("g2", "g4"))
                .after(move("d8", "h4"));

        assertThat(evaluator.evaluate(position)).isEqualTo(GameStatus.CHECKMATE);
    }

    @Test
    void kingWithoutMovesAndNotInCheckIsStalemate() {
        Position position = with(Color.Black, Map.of(
                Square.of("h8"), Piece.BlackKing,
                Square.of("f7"), Piece.WhiteKing,
                Square.of("g6"), Piece.WhiteQueen));

        assertThat(evaluator.evaluate(position)).isEqualTo(GameStatus.STALEMATE);
    }

    @Test
    void fiftyMovesWithoutCaptureOrPawnMoveIsADraw() {
        Board board = new Board(Map.of(
                Square.of("e1"), Piece.WhiteKing, Square.of("a1"), Piece.WhiteRook, Square.of("e8"), Piece.BlackKing));
        Position position = new Position(board, new State(Color.White, Set.of(), Optional.empty(), 100, 80));

        assertThat(evaluator.evaluate(position)).isEqualTo(GameStatus.DRAW);
    }

    @Test
    void insufficientMaterialIsADraw() {
        assertThat(evaluator.evaluate(kingsAnd(Map.of()))).isEqualTo(GameStatus.DRAW);
        assertThat(evaluator.evaluate(kingsAnd(Map.of(Square.of("c3"), Piece.WhiteKnight)))).isEqualTo(GameStatus.DRAW);
        assertThat(evaluator.evaluate(kingsAnd(Map.of(Square.of("c3"), Piece.BlackBishop)))).isEqualTo(GameStatus.DRAW);
    }

    @Test
    void enoughMaterialKeepsTheGameGoing() {
        assertThat(evaluator.evaluate(kingsAnd(Map.of(Square.of("a1"), Piece.WhiteRook)))).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(evaluator.evaluate(kingsAnd(Map.of(Square.of("c3"), Piece.WhiteKnight, Square.of("c4"), Piece.WhiteBishop))))
                .isEqualTo(GameStatus.IN_PROGRESS);
    }

    private static Position kingsAnd(Map<Square, Piece> extra) {
        Map<Square, Piece> pieces = new HashMap<>(extra);
        pieces.put(Square.of("e1"), Piece.WhiteKing);
        pieces.put(Square.of("e8"), Piece.BlackKing);
        return with(Color.White, pieces);
    }

    @Test
    void productionRulesBuildAnEvaluatorThatSpotsCheckmate() {
        Position position = initial()
                .after(move("f2", "f3"))
                .after(move("e7", "e5"))
                .after(move("g2", "g4"))
                .after(move("d8", "h4"));

        assertThat(ChessRules.statusEvaluator().evaluate(position)).isEqualTo(GameStatus.CHECKMATE);
    }
}
