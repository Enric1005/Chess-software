package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.PlayerSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonPlayerSerializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonPlayerSerializerTest {
    private final PlayerSerializer serializer = new JsonPlayerSerializer();

    @Test
    void writesARegisteredPlayer() {
        assertThat(serializer.serialize(Player.registered("player-1", "ana", "account-1")))
                .isEqualTo("{\"id\":\"player-1\",\"username\":\"ana\",\"accountId\":\"account-1\",\"guest\":false}");
    }

    @Test
    void writesANullAccountForAGuest() {
        assertThat(serializer.serialize(Player.guest("3f2a91bc-1")))
                .isEqualTo("{\"id\":\"3f2a91bc-1\",\"username\":\"invitado_3f2a91bc\",\"accountId\":null,\"guest\":true}");
    }
}
