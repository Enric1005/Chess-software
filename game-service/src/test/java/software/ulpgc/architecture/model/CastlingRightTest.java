package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

class CastlingRightTest {

    @Test
    void matchesTheKingMoveOfEachCastling() {
        assertThat(CastlingRight.matching(move("e1", "g1"))).contains(CastlingRight.WHITE_KING_SIDE);
        assertThat(CastlingRight.matching(move("e1", "c1"))).contains(CastlingRight.WHITE_QUEEN_SIDE);
        assertThat(CastlingRight.matching(move("e8", "g8"))).contains(CastlingRight.BLACK_KING_SIDE);
        assertThat(CastlingRight.matching(move("e8", "c8"))).contains(CastlingRight.BLACK_QUEEN_SIDE);
        assertThat(CastlingRight.matching(move("e1", "f1"))).isEmpty();
    }

    @Test
    void isLostWhenKingOrRookLeaveOrTheRookIsCaptured() {
        assertThat(CastlingRight.WHITE_KING_SIDE.isLostBy(move("e1", "e2"))).isTrue();
        assertThat(CastlingRight.WHITE_KING_SIDE.isLostBy(move("h1", "h5"))).isTrue();
        assertThat(CastlingRight.WHITE_KING_SIDE.isLostBy(move("b7", "h1"))).isTrue();
        assertThat(CastlingRight.WHITE_KING_SIDE.isLostBy(move("a1", "a5"))).isFalse();
    }

    @Test
    void knowsTheRookMovementOfEachCastling() {
        assertThat(CastlingRight.WHITE_KING_SIDE.rookFrom()).isEqualTo(Square.of("h1"));
        assertThat(CastlingRight.WHITE_KING_SIDE.rookTo()).isEqualTo(Square.of("f1"));
        assertThat(CastlingRight.BLACK_QUEEN_SIDE.rookFrom()).isEqualTo(Square.of("a8"));
        assertThat(CastlingRight.BLACK_QUEEN_SIDE.rookTo()).isEqualTo(Square.of("d8"));
    }

    private static Move move(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }
}
