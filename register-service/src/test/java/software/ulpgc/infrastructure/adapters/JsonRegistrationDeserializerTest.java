package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.ports.RegistrationDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonRegistrationDeserializer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonRegistrationDeserializerTest {
    private final RegistrationDeserializer deserializer = new JsonRegistrationDeserializer();

    @Test
    void readsEveryFieldAndTrimsNamesAndEmail() {
        String body = """
                {"firstName":" Ana ","lastName":"Pérez ","birthDate":"2005-03-27","email":" ana@example.com",
                "username":"ana","password":"12345678","role":"PLAYER"}""";

        assertThat(deserializer.deserialize(body)).contains(Registrations.valid());
    }

    @Test
    void keepsTheSpacesOfThePassword() {
        assertThat(deserializer.deserialize("{\"password\":\" clave \"}").orElseThrow().password()).isEqualTo(" clave ");
    }

    @Test
    void missingOrBlankFieldsAreEmpty() {
        Registration empty = new Registration("", "", Optional.empty(), "", "", "", Optional.empty());

        assertThat(deserializer.deserialize("{}")).contains(empty);
        assertThat(deserializer.deserialize("{\"birthDate\":\"\",\"role\":\"\"}")).contains(empty);
    }

    @Test
    void unreadableDataIsEmpty() {
        assertThat(List.of("", "not json", "[]", "{\"birthDate\":\"27/03/2005\"}", "{\"role\":\"ADMIN\"}", "{\"email\":null}"))
                .allMatch(body -> deserializer.deserialize(body).isEmpty());
    }
}
