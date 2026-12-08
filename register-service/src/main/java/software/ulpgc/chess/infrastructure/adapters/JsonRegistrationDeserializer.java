package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.ports.RegistrationDeserializer;

import java.time.LocalDate;
import java.util.Optional;

public class JsonRegistrationDeserializer implements RegistrationDeserializer {

    @Override
    public Optional<Registration> deserialize(String body) {
        try {
            return Optional.of(registrationIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private Registration registrationIn(JsonObject json) {
        return new Registration(
                textOf(json, "firstName").strip(),
                textOf(json, "lastName").strip(),
                filledTextOf(json, "birthDate").map(LocalDate::parse),
                textOf(json, "email").strip(),
                textOf(json, "username"),
                textOf(json, "password"),
                filledTextOf(json, "role").map(Role::valueOf));
    }

    private Optional<String> filledTextOf(JsonObject json, String field) {
        String text = textOf(json, field);
        return text.isBlank() ? Optional.empty() : Optional.of(text);
    }

    private String textOf(JsonObject json, String field) {
        return json.has(field) ? json.get(field).getAsString() : "";
    }
}
