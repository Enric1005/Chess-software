package software.ulpgc.architecture.domain;

import software.ulpgc.chess.architecture.domain.ChessRules;
import software.ulpgc.chess.architecture.domain.rules.PromotionRule;
import java.util.Set;
import java.util.Optional;
import software.ulpgc.chess.architecture.model.CastlingRight;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.rules.NotCapturingOwnPieceRule;
import software.ulpgc.chess.architecture.domain.rules.OriginOccupiedRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.move;

class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator(List.of(
            new OriginOccupiedRule(),
            new TurnRule(),
            new NotCapturingOwnPieceRule()));

    @Test
    void acceptsMoveThatPassesEveryRule() {
        assertThat(validator.firstViolation(initial(), move("e2", "e4"))).isEmpty();
        assertThat(validator.isValid(initial(), move("e2", "e4"))).isTrue();
    }

    @Test
    void reportsEmptyOriginBeforeCheckingTheTurn() {
        assertThat(validator.firstViolation(initial(), move("e4", "e5"))).contains(new OriginOccupiedRule().reason());
    }

    @Test
    void reportsWrongTurn() {
        assertThat(validator.firstViolation(initial(), move("e7", "e5"))).contains(new TurnRule().reason());
        assertThat(validator.isValid(initial(), move("e7", "e5"))).isFalse();
    }

    @Test
    void reportsCaptureOfOwnPiece() {
        assertThat(validator.firstViolation(initial(), move("a1", "a2"))).contains(new NotCapturingOwnPieceRule().reason());
    }

    @Test
    void returnsTheReasonOfTheFirstFailingRuleInOrder() {
        MoveValidator validator = new MoveValidator(List.of(passing(), failing("first"), failing("second")));

        assertThat(validator.firstViolation(initial(), move("e2", "e4"))).contains("first");
    }

    @Test
    void acceptsEverythingWithoutRules() {
        assertThat(new MoveValidator(List.of()).isValid(initial(), move("e4", "e5"))).isTrue();
    }

    private static Rule passing() {
        return fixedRule(true, "never shown");
    }

    private static Rule failing(String reason) {
        return fixedRule(false, reason);
    }

    private static Rule fixedRule(boolean result, String reason) {
        return new Rule() {
            @Override
            public boolean check(Position position, Move move) {
                return result;
            }

            @Override
            public String reason() {
                return reason;
            }
        };
    }

    @Test
    void completeValidatorAcceptsLegalOpeningMoves() {
        MoveValidator complete = ChessRules.validator();

        assertThat(complete.isValid(initial(), move("e2", "e4"))).isTrue();
        assertThat(complete.isValid(initial(), move("g1", "f3"))).isTrue();
    }

    @Test
    void completeValidatorReportsEachKindOfViolation() {
        MoveValidator complete = ChessRules.validator();

        assertThat(complete.firstViolation(initial(), move("e4", "e5"))).contains(new OriginOccupiedRule().reason());
        assertThat(complete.firstViolation(initial(), move("e7", "e5"))).contains(new TurnRule().reason());
        assertThat(complete.firstViolation(initial(), move("a1", "a2"))).contains(new NotCapturingOwnPieceRule().reason());
        assertThat(complete.firstViolation(initial(), move("a1", "a3"))).contains(ChessRules.movementRule().reason());
    }

    @Test
    void completeValidatorRejectsMovingAPinnedPiece() {
        MoveValidator complete = ChessRules.validator();
        Position pinned = Positions.with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteBishop,
                Square.of("e8"), Piece.BlackRook));

        assertThat(complete.firstViolation(pinned, move("e2", "d3"))).contains(new KingSafetyRule((position, color) -> true).reason());
    }

    @Test
    void completeValidatorAcceptsCastlingAndEnPassant() {
        MoveValidator complete = ChessRules.validator();
        Position castling = Positions.with(Color.White,
                Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("h1"), Piece.WhiteRook, Square.of("e8"), Piece.BlackKing),
                Set.of(CastlingRight.WHITE_KING_SIDE), Optional.empty());
        Position enPassant = Positions.with(Color.White,
                Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("e5"), Piece.WhitePawn, Square.of("d5"), Piece.BlackPawn, Square.of("e8"), Piece.BlackKing),
                Set.of(), Optional.of(Square.of("d6")));

        assertThat(complete.isValid(castling, move("e1", "g1"))).isTrue();
        assertThat(complete.isValid(enPassant, move("e5", "d6"))).isTrue();
    }

    @Test
    void completeValidatorRejectsCastlingThroughCheck() {
        Position position = Positions.with(Color.White,
                Map.of(Square.of("e1"), Piece.WhiteKing, Square.of("h1"), Piece.WhiteRook, Square.of("f8"), Piece.BlackRook, Square.of("a8"), Piece.BlackKing),
                Set.of(CastlingRight.WHITE_KING_SIDE), Optional.empty());

        assertThat(ChessRules.validator().isValid(position, move("e1", "g1"))).isFalse();
    }

    @Test
    void completeValidatorRequiresAPromotionOnTheLastRank() {
        Position position = Positions.with(Color.White, Map.of(
                Square.of("a7"), Piece.WhitePawn, Square.of("h1"), Piece.WhiteKing, Square.of("h8"), Piece.BlackKing));

        assertThat(ChessRules.validator().firstViolation(position, move("a7", "a8"))).contains(new PromotionRule().reason());
        assertThat(ChessRules.validator().isValid(position, new Move(Square.of("a7"), Square.of("a8"), Optional.of(Piece.WhiteQueen)))).isTrue();
    }
}
