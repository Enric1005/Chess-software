package software.ulpgc.infrastructure.adapters;

import java.time.Instant;
import java.time.Duration;
import software.ulpgc.chess.architecture.model.GameClock;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameSerializer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonGameSerializationTest {
    private final GameSerializer serializer = new JsonGameSerializer(new FenPositionSerializer());
    private final GameDeserializer deserializer = new JsonGameDeserializer(
            new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));

    @Test
    void writesTheGameAsJsonWithThePositionInFen() {
        JsonObject json = JsonParser.parseString(serializer.serialize(Game.waiting("game-1", "white-1"))).getAsJsonObject();

        assertThat(json.get("id").getAsString()).isEqualTo("game-1");
        assertThat(json.get("whitePlayerId").getAsString()).isEqualTo("white-1");
        assertThat(json.get("blackPlayerId").isJsonNull()).isTrue();
        assertThat(json.get("status").getAsString()).isEqualTo("WAITING");
        assertThat(json.get("fen").getAsString()).isEqualTo("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        assertThat(json.getAsJsonArray("moves")).isEmpty();
        assertThat(json.get("version").getAsInt()).isZero();
    }

    @Test
    void roundTripsAWaitingGame() {
        Game game = Game.waiting("game-1", "white-1");

        assertThat(deserializer.deserialize(serializer.serialize(game))).isEqualTo(game);
    }

    @Test
    void roundTripsAGameInProgressWithMovesAndPromotion() {
        Move kingPawn = new Move(Square.of("e2"), Square.of("e4"));
        Move promotion = new Move(Square.of("a7"), Square.of("a8"), Optional.of(Piece.WhiteQueen));
        Game game = new Game("game-2", "white-1", Optional.of("black-1"), GameStatus.IN_PROGRESS,
                Position.initial().after(kingPawn), List.of(kingPawn, promotion),
                new GameClock(Optional.of(Duration.ofMinutes(5)), Duration.ofMillis(281_500), Duration.ofMinutes(5), Optional.of(Instant.parse("2026-11-28T12:00:00Z"))),
                new Room(Optional.of("Sala de Ana"), Optional.of("K7P2QX")), 7);

        assertThat(deserializer.deserialize(serializer.serialize(game))).isEqualTo(game);
    }

    @Test
    void writesAListOfGamesAsAJsonArray() {
        String json = serializer.serializeAll(List.of(Game.waiting("game-1", "white-1"), Game.waiting("game-2", "white-2")));

        assertThat(JsonParser.parseString(json).getAsJsonArray()).hasSize(2);
        assertThat(serializer.serializeAll(List.of())).isEqualTo("[]");
    }

    @Test
    void roundTripsAnUnlimitedGame() {
        Game game = Game.waiting("game-3", "white-1", GameClock.unlimited()).joinedBy("black-1", Instant.parse("2026-11-28T12:00:00Z"));

        assertThat(deserializer.deserialize(serializer.serialize(game))).isEqualTo(game);
    }
}
