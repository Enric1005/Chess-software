package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.ports.PositionSerializer;

import java.time.Instant;
import java.util.Optional;

public class JsonMatchWriter {
    private final PositionSerializer positionSerializer;

    public JsonMatchWriter(PositionSerializer positionSerializer) {
        this.positionSerializer = positionSerializer;
    }

    public JsonObject write(Game game, Optional<String> winnerPlayerId, Instant endedAt) {
        JsonObject json = new JsonObject();
        json.addProperty("gameId", game.id());
        json.addProperty("whitePlayerId", game.whitePlayerId());
        json.addProperty("blackPlayerId", game.blackPlayerId().orElseThrow());
        json.addProperty("result", resultOf(game, winnerPlayerId));
        json.addProperty("endReason", game.status().name());
        json.addProperty("endedAt", endedAt.toString());
        json.add("moves", movesOf(game));
        return json;
    }

    private String resultOf(Game game, Optional<String> winnerPlayerId) {
        if (winnerPlayerId.isEmpty()) return "DRAW";
        return winnerPlayerId.get().equals(game.whitePlayerId()) ? "WHITE_WINS" : "BLACK_WINS";
    }

    private JsonArray movesOf(Game game) {
        JsonArray moves = new JsonArray();
        Position position = Position.initial();
        for (Move move : game.moves()) {
            position = position.after(move);
            moves.add(moveOf(move, position));
        }
        return moves;
    }

    private JsonObject moveOf(Move move, Position after) {
        JsonObject json = new JsonObject();
        json.addProperty("from", move.from().notation());
        json.addProperty("to", move.to().notation());
        if (move.promotion().isPresent()) json.addProperty("promotion", String.valueOf(move.promotion().get().symbol()).toUpperCase());
        json.addProperty("fenAfter", positionSerializer.serialize(after));
        return json;
    }
}
