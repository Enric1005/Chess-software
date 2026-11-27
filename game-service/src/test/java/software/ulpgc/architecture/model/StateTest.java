package software.ulpgc.architecture.model;

import java.util.EnumSet;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.CastlingRight;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class StateTest {

    @Test
    void keepsADefensiveCopyOfCastlingRights() {
        Set<CastlingRight> rights = new HashSet<>(Set.of(CastlingRight.WHITE_KING_SIDE));
        State state = new State(Color.White, rights, Optional.empty(), 0, 1);

        rights.add(CastlingRight.BLACK_QUEEN_SIDE);

        assertThat(state.castlingRights()).containsExactly(CastlingRight.WHITE_KING_SIDE);
    }

    @Test
    void passesTheTurnAndKeepsFullmoveNumberAfterWhiteMoves() {
        State state = new State(Color.White, Set.of(), Optional.empty(), 3, 7);

        State after = state.afterMove(false);

        assertThat(after.side()).isEqualTo(Color.Black);
        assertThat(after.halfmoveClock()).isEqualTo(4);
        assertThat(after.fullmoveNumber()).isEqualTo(7);
    }

    @Test
    void incrementsFullmoveNumberAfterBlackMoves() {
        State state = new State(Color.Black, Set.of(), Optional.empty(), 3, 7);

        State after = state.afterMove(false);

        assertThat(after.side()).isEqualTo(Color.White);
        assertThat(after.fullmoveNumber()).isEqualTo(8);
    }

    @Test
    void resetsHalfmoveClockWhenRequested() {
        State state = new State(Color.White, Set.of(), Optional.empty(), 12, 20);

        assertThat(state.afterMove(true).halfmoveClock()).isZero();
    }

    @Test
    void keepsCastlingRightsAndClearsEnPassantTarget() {
        Set<CastlingRight> rights = Set.of(CastlingRight.WHITE_KING_SIDE, CastlingRight.BLACK_KING_SIDE);
        State state = new State(Color.Black, rights, Optional.of(Square.of("e3")), 0, 1);

        State after = state.afterMove(false);

        assertThat(after.castlingRights()).isEqualTo(rights);
        assertThat(after.enPassantTarget()).isEmpty();
    }

    @Test
    void removesOnlyTheLostCastlingRights() {
        State state = new State(Color.White, Set.of(CastlingRight.WHITE_KING_SIDE, CastlingRight.BLACK_KING_SIDE), Optional.empty(), 0, 1);

        assertThat(state.withoutCastlingRights(Set.of(CastlingRight.WHITE_KING_SIDE)).castlingRights())
                .containsExactly(CastlingRight.BLACK_KING_SIDE);
    }

    @Test
    void replacesTheEnPassantTarget() {
        State state = new State(Color.White, Set.of(), Optional.empty(), 0, 1);

        assertThat(state.withEnPassantTarget(Optional.of(Square.of("e3"))).enPassantTarget()).contains(Square.of("e3"));
    }

    @Test
    void initialStateHasWhiteToMoveWithAllCastlingRights() {
        assertThat(State.initial()).isEqualTo(new State(Color.White, EnumSet.allOf(CastlingRight.class), Optional.empty(), 0, 1));
    }
}
