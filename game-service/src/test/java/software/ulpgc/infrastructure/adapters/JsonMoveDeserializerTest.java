package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.MoveDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonMoveDeserializer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonMoveDeserializerTest {
    private final MoveDeserializer deserializer = new JsonMoveDeserializer();

    @Test
    void readsOriginAndDestination() {
        assertThat(deserializer.deserialize("{\"from\":\"e2\",\"to\":\"e4\"}"))
                .contains(new Move(Square.of("e2"), Square.of("e4")));
    }

    @Test
    void readsThePromotionPieceBySymbol() {
        assertThat(deserializer.deserialize("{\"from\":\"a7\",\"to\":\"a8\",\"promotion\":\"Q\"}"))
                .contains(new Move(Square.of("a7"), Square.of("a8"), Optional.of(Piece.WhiteQueen)));
        assertThat(deserializer.deserialize("{\"from\":\"h2\",\"to\":\"h1\",\"promotion\":\"n\"}"))
                .contains(new Move(Square.of("h2"), Square.of("h1"), Optional.of(Piece.BlackKnight)));
    }

    @Test
    void rejectsMalformedBodies() {
        for (String body : List.of(
                "", "not json", "[1,2]", "{}", "{\"from\":\"e2\"}",
                "{\"from\":\"e9\",\"to\":\"e4\"}", "{\"from\":\"E2\",\"to\":\"e4\"}",
                "{\"from\":\"e2\",\"to\":\"e4\",\"promotion\":\"K\"}", "{\"from\":{},\"to\":\"e4\"}")) {
            assertThat(deserializer.deserialize(body)).as(body).isEmpty();
        }
    }
}
