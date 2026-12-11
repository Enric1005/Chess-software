package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.ports.GameFactStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlGameFactStore;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlGameFactStoreTest {
    private final MySqlDatabase database =
            new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
    private final GameFactStore store = new MySqlGameFactStore(database).createTableIfMissing();
    private final String gameId = "Test_" + UUID.randomUUID();

    @AfterEach
    void removeTestFacts() {
        database.run(connection -> connection.prepareStatement("DELETE FROM game_facts WHERE game_id LIKE 'Test\\_%'").executeUpdate());
    }

    @Test
    void findsNothingForAnUnknownGame() {
        assertThat(store.find(gameId)).isEmpty();
    }

    @Test
    void savesAGameJustCreated() {
        GameFact fact = GameFact.created(gameId, "ana");

        store.save(fact);

        assertThat(store.find(gameId)).contains(fact);
    }

    @Test
    void replacesTheFactWithItsLatestState() {
        GameFact created = GameFact.created(gameId, "ana");
        GameFact ended = created.joinedBy("luis", Instant.parse("2026-12-11T10:00:00.250Z")).withMove("e2e4").withMove("e7e5")
                .endedWith(Optional.of("luis"), Instant.parse("2026-12-11T10:05:00.500Z"));

        store.save(created);
        store.save(ended);

        assertThat(store.find(gameId)).contains(ended);
    }
}
