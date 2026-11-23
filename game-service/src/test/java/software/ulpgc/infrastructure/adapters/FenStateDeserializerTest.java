package software.ulpgc.infrastructure.adapters;

import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.StateDeserializer;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class FenStateDeserializerTest {
    private final StateDeserializer deserializer = new FenStateDeserializer();

    @Test
    void deserializesInitialState() {
        State state = deserializer.deserialize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        assertThat(state).isEqualTo(new State(Color.White, EnumSet.allOf(CastlingRight.class), Optional.empty(), 0, 1));
    }

    @Test
    void deserializesBlackToMoveWithEnPassantTargetAndCounters() {
        State state = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 b Kq e3 5 12");

        assertThat(state).isEqualTo(new State(
                Color.Black,
                Set.of(CastlingRight.WHITE_KING_SIDE, CastlingRight.BLACK_QUEEN_SIDE),
                Optional.of(Square.of("e3")),
                5,
                12));
    }

    @Test
    void deserializesNoCastlingRights() {
        State state = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 w - - 0 1");

        assertThat(state.castlingRights()).isEmpty();
    }
}
