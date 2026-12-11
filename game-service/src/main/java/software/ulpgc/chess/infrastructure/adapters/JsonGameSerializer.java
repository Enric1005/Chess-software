package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.PositionSerializer;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class JsonGameSerializer implements GameSerializer {
    private final PositionSerializer positionSerializer;

    public JsonGameSerializer(PositionSerializer positionSerializer) {
        this.positionSerializer = positionSerializer;
    }

    @Override
    public String serialize(Game game) {
        return jsonOf(game).toString();
    }

    @Override
    public String serializeAll(List<Game> games) {
        JsonArray array = new JsonArray();
        for (Game game : games) {
            array.add(jsonOf(game));
        }
        return array.toString();
    }

    private JsonObject jsonOf(Game game) {
        JsonObject json = new JsonObject();
        json.addProperty("id", game.id());
        json.addProperty("whitePlayerId", game.whitePlayerId());
        json.addProperty("blackPlayerId", game.blackPlayerId().orElse(null));
        json.addProperty("status", game.status().name());
        json.addProperty("name", game.room().name().orElse(null));
        json.addProperty("code", game.room().code().orElse(null));
        json.addProperty("fen", positionSerializer.serialize(game.position()));
        json.add("moves", movesOf(game.moves()));
        json.add("clock", clockOf(game.clock()));
        json.addProperty("version", game.version());
        return json;
    }

    private JsonObject clockOf(GameClock clock) {
        JsonObject json = new JsonObject();
        json.addProperty("limitSeconds", clock.limit().map(Duration::toSeconds).orElse(null));
        json.addProperty("whiteRemainingMillis", clock.whiteRemaining().toMillis());
        json.addProperty("blackRemainingMillis", clock.blackRemaining().toMillis());
        json.addProperty("turnStartedAt", clock.turnStartedAt().map(Instant::toString).orElse(null));
        return json;
    }

    private JsonArray movesOf(List<Move> moves) {
        JsonArray array = new JsonArray();
        for (Move move : moves) {
            array.add(moveOf(move));
        }
        return array;
    }

    private JsonObject moveOf(Move move) {
        JsonObject json = new JsonObject();
        json.addProperty("from", move.from().notation());
        json.addProperty("to", move.to().notation());
        if (move.promotion().isPresent()) json.addProperty("promotion", String.valueOf(move.promotion().get().symbol()));
        return json;
    }
}
