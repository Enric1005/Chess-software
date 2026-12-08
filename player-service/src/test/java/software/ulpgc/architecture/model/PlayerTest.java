package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerTest {

    @Test
    void aRegisteredPlayerBelongsToAnAccount() {
        assertThat(Player.registered("player-1", "ana", "account-1"))
                .isEqualTo(new Player("player-1", "ana", Optional.of("account-1"), false));
    }

    @Test
    void aGuestHasNoAccountAndTakesTheNameFromTheId() {
        assertThat(Player.guest("3f2a91bc-0000-0000-0000-000000000000"))
                .isEqualTo(new Player("3f2a91bc-0000-0000-0000-000000000000", "invitado_3f2a91bc", Optional.empty(), true));
    }

    @Test
    void anUnlinkedPlayerKeepsTheNameButNotTheAccount() {
        Player player = Player.registered("player-1", "ana", "account-1").unlinked();

        assertThat(player).isEqualTo(new Player("player-1", "ana", Optional.empty(), false));
    }
}
