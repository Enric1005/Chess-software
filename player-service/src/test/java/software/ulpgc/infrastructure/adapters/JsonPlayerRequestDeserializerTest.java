package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.PlayerRequest;
import software.ulpgc.chess.architecture.ports.PlayerRequestDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonPlayerRequestDeserializer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonPlayerRequestDeserializerTest {
    private final PlayerRequestDeserializer deserializer = new JsonPlayerRequestDeserializer();

    @Test
    void readsThePlayerOfAnAccount() {
        assertThat(deserializer.deserialize("{\"username\":\"ana\",\"accountId\":\"account-1\"}"))
                .contains(new PlayerRequest(Optional.of("ana"), Optional.of("account-1"), false));
    }

    @Test
    void readsAGuest() {
        assertThat(deserializer.deserialize("{\"guest\":true}"))
                .contains(new PlayerRequest(Optional.empty(), Optional.empty(), true));
    }

    @Test
    void unreadableDataIsEmpty() {
        assertThat(List.of("", "not json", "[]", "{\"username\":null}", "{\"username\":{}}")).allMatch(body -> deserializer.deserialize(body).isEmpty());
    }
}
