package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlPlayerStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlPlayerStoreTest {
    private final String id = UUID.randomUUID().toString();
    private final String username = "Test_" + id.substring(0, 8);
    private final Player registered = Player.registered(id, username, "account-" + id);
    private PlayerStore store;

    @BeforeEach
    void connect() {
        store = new MySqlPlayerStore(new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD")))
                .createTableIfMissing();
    }

    @Test
    void addsARegisteredPlayerAndFindsItByIdAndUsername() {
        assertThat(store.add(registered)).isTrue();

        assertThat(store.find(id)).contains(registered);
        assertThat(store.findByUsername(username)).contains(registered);
    }

    @Test
    void addsSeveralGuestsWithoutAccount() {
        Player first = Player.guest(UUID.randomUUID().toString());
        Player second = Player.guest(UUID.randomUUID().toString());

        assertThat(store.add(first)).isTrue();
        assertThat(store.add(second)).isTrue();
        assertThat(store.find(second.id())).contains(second);
    }

    @Test
    void anUnknownPlayerIsEmpty() {
        assertThat(store.find(id)).isEmpty();
        assertThat(store.findByUsername(username)).isEmpty();
    }

    @Test
    void rejectsAUsernameInUseEvenWithOtherCapitalLetters() {
        String otherId = UUID.randomUUID().toString();
        store.add(registered);

        assertThat(store.add(Player.registered(otherId, username.toUpperCase(), "account-" + otherId))).isFalse();
        assertThat(store.find(otherId)).isEmpty();
    }

    @Test
    void keepsTheUsernameReservedAfterUnlinkingTheAccount() {
        String otherId = UUID.randomUUID().toString();
        store.add(registered);

        store.update(registered.unlinked());

        assertThat(store.find(id)).contains(registered.unlinked());
        assertThat(store.add(Player.registered(otherId, username, "account-" + otherId))).isFalse();
    }
}
