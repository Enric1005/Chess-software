package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.chess.infrastructure.adapters.JsonAccountSerializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonAccountSerializerTest {

    @Test
    void writesNeitherPersonalDataNorTheHash() {
        assertThat(new JsonAccountSerializer().serialize(Registrations.valid().toAccount("account-1", "hash")))
                .isEqualTo("{\"id\":\"account-1\",\"username\":\"ana\",\"role\":\"PLAYER\"}");
    }
}
