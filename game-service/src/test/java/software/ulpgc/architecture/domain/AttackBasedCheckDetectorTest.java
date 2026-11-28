package software.ulpgc.architecture.domain;

import software.ulpgc.chess.architecture.domain.ChessRules;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.Positions.initial;
import static software.ulpgc.architecture.domain.Positions.with;

class AttackBasedCheckDetectorTest {
    private final CheckDetector detector = ChessRules.checkDetector();

    @Test
    void nobodyIsInCheckAtTheStart() {
        assertThat(detector.isInCheck(initial(), Color.White)).isFalse();
        assertThat(detector.isInCheck(initial(), Color.Black)).isFalse();
    }

    @Test
    void rookOnAnOpenFileGivesCheck() {
        Position position = kingAndAttacker(Piece.BlackRook, "e8");

        assertThat(detector.isInCheck(position, Color.White)).isTrue();
    }

    @Test
    void pieceInBetweenBlocksTheCheck() {
        Position position = with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e4"), Piece.WhiteKnight,
                Square.of("e8"), Piece.BlackRook));

        assertThat(detector.isInCheck(position, Color.White)).isFalse();
    }

    @Test
    void knightAndBishopGiveCheck() {
        assertThat(detector.isInCheck(kingAndAttacker(Piece.BlackKnight, "f3"), Color.White)).isTrue();
        assertThat(detector.isInCheck(kingAndAttacker(Piece.BlackBishop, "a5"), Color.White)).isTrue();
    }

    @Test
    void pawnGivesCheckOnlyDiagonallyForward() {
        assertThat(detector.isInCheck(kingAndAttacker(Piece.BlackPawn, "d2"), Color.White)).isTrue();
        assertThat(detector.isInCheck(kingAndAttacker(Piece.BlackPawn, "e2"), Color.White)).isFalse();
    }

    @Test
    void ownPiecesNeverGiveCheck() {
        assertThat(detector.isInCheck(kingAndAttacker(Piece.WhiteRook, "e8"), Color.White)).isFalse();
    }

    @Test
    void checksTheKingOfTheRequestedColor() {
        Position position = with(Color.White, Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e8"), Piece.BlackKing,
                Square.of("e5"), Piece.WhiteQueen));

        assertThat(detector.isInCheck(position, Color.Black)).isTrue();
        assertThat(detector.isInCheck(position, Color.White)).isFalse();
    }

    @Test
    void positionWithoutKingIsNotInCheck() {
        Position position = with(Color.White, Map.of(Square.of("e8"), Piece.BlackRook));

        assertThat(detector.isInCheck(position, Color.White)).isFalse();
    }

    private static Position kingAndAttacker(Piece attacker, String square) {
        return with(Color.White, Map.of(Square.of("e1"), Piece.WhiteKing, Square.of(square), attacker));
    }
}
