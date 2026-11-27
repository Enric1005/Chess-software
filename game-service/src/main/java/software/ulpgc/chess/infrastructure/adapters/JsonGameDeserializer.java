package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.PositionDeserializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonGameDeserializer implements GameDeserializer {
    private final PositionDeserializer positionDeserializer;

    public JsonGameDeserializer(PositionDeserializer positionDeserializer) {
        this.positionDeserializer = positionDeserializer;
    }

    @Override
    public Game deserialize(String data) {
        JsonObject json = JsonParser.parseString(data).getAsJsonObject();
        return new Game(
                json.get("id").getAsString(),
                json.get("whitePlayerId").getAsString(),
                optionalString(json, "blackPlayerId"),
                GameStatus.valueOf(json.get("status").getAsString()),
                positionDeserializer.deserialize(json.get("fen").getAsString()),
                movesOf(json.getAsJsonArray("moves")),
                json.get("version").getAsInt());
    }

    private Optional<String> optionalString(JsonObject json, String name) {
        if (!json.has(name) || json.get(name).isJsonNull()) return Optional.empty();
        return Optional.of(json.get(name).getAsString());
    }

    private List<Move> movesOf(JsonArray array) {
        List<Move> moves = new ArrayList<>();
        for (JsonElement element : array) {
            moves.add(moveOf(element.getAsJsonObject()));
        }
        return moves;
    }

    private Move moveOf(JsonObject json) {
        return new Move(
                Square.of(json.get("from").getAsString()),
                Square.of(json.get("to").getAsString()),
                promotionOf(json));
    }

    private Optional<Piece> promotionOf(JsonObject json) {
        Optional<String> symbol = optionalString(json, "promotion");
        if (symbol.isEmpty()) return Optional.empty();
        return Optional.of(Piece.fromSymbol(symbol.get().charAt(0)));
    }
}
