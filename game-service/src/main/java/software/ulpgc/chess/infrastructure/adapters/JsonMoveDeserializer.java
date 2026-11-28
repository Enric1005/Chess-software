package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.MoveDeserializer;

import java.util.Optional;

public class JsonMoveDeserializer implements MoveDeserializer {
    private static final String squarePattern = "[a-h][1-8]";
    private static final String promotionPattern = "[QRBNqrbn]";

    @Override
    public Optional<Move> deserialize(String body) {
        Optional<JsonObject> json = objectIn(body);
        if (json.isEmpty() || !hasValidFields(json.get())) return Optional.empty();
        return Optional.of(moveOf(json.get()));
    }

    private Optional<JsonObject> objectIn(String body) {
        try {
            JsonElement element = JsonParser.parseString(body);
            return element.isJsonObject() ? Optional.of(element.getAsJsonObject()) : Optional.empty();
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private boolean hasValidFields(JsonObject json) {
        return matches(json, "from", squarePattern)
                && matches(json, "to", squarePattern)
                && (!json.has("promotion") || matches(json, "promotion", promotionPattern));
    }

    private boolean matches(JsonObject json, String field, String pattern) {
        return json.has(field) && json.get(field).isJsonPrimitive() && json.get(field).getAsString().matches(pattern);
    }

    private Move moveOf(JsonObject json) {
        return new Move(
                Square.of(json.get("from").getAsString()),
                Square.of(json.get("to").getAsString()),
                promotionOf(json));
    }

    private Optional<Piece> promotionOf(JsonObject json) {
        if (!json.has("promotion")) return Optional.empty();
        return Optional.of(Piece.fromSymbol(json.get("promotion").getAsString().charAt(0)));
    }
}
