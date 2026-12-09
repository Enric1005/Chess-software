package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.ports.CredentialsDeserializer;

import java.util.Optional;

public class JsonCredentialsDeserializer implements CredentialsDeserializer {

    @Override
    public Optional<Credentials> deserialize(String body) {
        try {
            return Optional.of(credentialsIn(JsonParser.parseString(body).getAsJsonObject())).filter(this::isComplete);
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private Credentials credentialsIn(JsonObject json) {
        return new Credentials(json.get("login").getAsString().strip(), json.get("password").getAsString());
    }

    private boolean isComplete(Credentials credentials) {
        return !credentials.login().isEmpty() && !credentials.password().isEmpty();
    }
}
