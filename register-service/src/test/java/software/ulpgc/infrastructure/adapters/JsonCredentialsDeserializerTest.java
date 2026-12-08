package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.ports.CredentialsDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonCredentialsDeserializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonCredentialsDeserializerTest {
    private final CredentialsDeserializer deserializer = new JsonCredentialsDeserializer();

    @Test
    void readsLoginAndPasswordAndTrimsOnlyTheLogin() {
        assertThat(deserializer.deserialize("{\"login\":\" ana \",\"password\":\" clave \"}")).contains(new Credentials("ana", " clave "));
    }

    @Test
    void incompleteOrUnreadableDataIsEmpty() {
        assertThat(List.of("", "not json", "[]", "{}", "{\"login\":\"ana\"}", "{\"password\":\"12345678\"}",
                "{\"login\":\" \",\"password\":\"12345678\"}", "{\"login\":\"ana\",\"password\":\"\"}"))
                .allMatch(body -> deserializer.deserialize(body).isEmpty());
    }
}
