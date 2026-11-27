package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.PositionDeserializer;
import software.ulpgc.chess.architecture.ports.PositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FenPositionSerializerTest {
    private final PositionSerializer serializer = new FenPositionSerializer();
    private final PositionDeserializer deserializer = new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());

    @Test
    void serializesTheInitialPosition() {
        assertThat(serializer.serialize(Position.initial())).isEqualTo("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    @Test
    void serializesThePositionAfterAMove() {
        Position after = Position.initial().after(new Move(Square.of("e2"), Square.of("e4")));

        assertThat(serializer.serialize(after)).isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
    }

    @Test
    void roundTripsFenThroughPosition() {
        for (String fen : List.of(
                "4k3/8/8/8/8/8/8/4K3 w - - 0 1",
                "r3k2r/8/8/3pP3/8/8/8/R3K2R w Kq d6 0 23",
                "8/P7/8/8/8/8/7p/K6k b - - 12 60")) {
            assertThat(serializer.serialize(deserializer.deserialize(fen))).isEqualTo(fen);
        }
    }
}
