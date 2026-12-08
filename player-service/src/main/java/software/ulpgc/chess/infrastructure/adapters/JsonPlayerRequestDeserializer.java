package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.PlayerRequest;
import software.ulpgc.chess.architecture.ports.PlayerRequestDeserializer;

import java.util.Optional;

public class JsonPlayerRequestDeserializer implements PlayerRequestDeserializer {

    @Override
    public Optional<PlayerRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private PlayerRequest requestIn(JsonObject json) {
        return new PlayerRequest(textOf(json, "username"), textOf(json, "accountId"), isGuest(json));
    }

    private Optional<String> textOf(JsonObject json, String field) {
        return Optional.ofNullable(json.get(field)).map(JsonElement::getAsString);
    }

    private boolean isGuest(JsonObject json) {
        return json.has("guest") && json.get("guest").getAsBoolean();
    }
}
