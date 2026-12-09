package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.SessionStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlSessionStore;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlSessionStoreTest {
    private final String token = "Test_" + UUID.randomUUID();
    private SessionStore store;

    @BeforeEach
    void connect() {
        store = new MySqlSessionStore(new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD")))
                .createTableIfMissing();
    }

    @Test
    void addsTheSessionOfAnAccountAndFindsIt() {
        Session session = new Session(token, Optional.of("account-1"), Optional.of("player-1"), Role.PLAYER, Optional.of(Instant.parse("2026-12-15T10:00:00Z")));

        store.add(session);

        assertThat(store.find(token)).contains(session);
    }

    @Test
    void keepsMissingValuesEmpty() {
        Session session = new Session(token, Optional.empty(), Optional.of("player-1"), Role.PLAYER, Optional.empty());

        store.add(session);

        assertThat(store.find(token)).contains(session);
    }

    @Test
    void removesASession() {
        store.add(new Session(token, Optional.empty(), Optional.of("player-1"), Role.PLAYER, Optional.empty()));

        store.remove(token);

        assertThat(store.find(token)).isEmpty();
    }

    @Test
    void anUnknownTokenIsEmpty() {
        assertThat(store.find(token)).isEmpty();
    }

    @Test
    void distinguishesCapitalLettersInTheToken() {
        store.add(new Session(token, Optional.empty(), Optional.empty(), Role.SPECTATOR, Optional.empty()));

        assertThat(store.find(token.toLowerCase())).isEmpty();
    }
}
