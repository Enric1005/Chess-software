package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.ports.OpeningStatsStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlOpeningStatsStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlOpeningStatsStoreTest {
    private final MySqlDatabase database =
            new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
    private final OpeningStatsStore store = new MySqlOpeningStatsStore(database).createTableIfMissing();
    private final String opening = "Test_" + UUID.randomUUID().toString().substring(0, 8);

    @AfterEach
    void removeTestStats() {
        database.run(connection -> connection.prepareStatement("DELETE FROM opening_stats WHERE opening LIKE 'Test\\_%'").executeUpdate());
    }

    @Test
    void givesEmptyStatsToAnOpeningNeverPlayed() {
        assertThat(store.openingStatsOf(opening)).isEqualTo(OpeningStats.empty(opening));
    }

    @Test
    void replacesTheStatsWithTheLatestOnes() {
        store.save(new OpeningStats(opening, 1, 1, 0, 0));
        store.save(new OpeningStats(opening, 2, 1, 0, 1));

        assertThat(store.openingStatsOf(opening)).isEqualTo(new OpeningStats(opening, 2, 1, 0, 1));
    }

    @Test
    void listsTheMostPlayedOpeningsFirst() {
        OpeningStats mostPlayed = new OpeningStats(opening + "a", 1_000_001, 1, 0, 1_000_000);
        OpeningStats secondMostPlayed = new OpeningStats(opening + "b", 1_000_000, 1_000_000, 0, 0);
        store.save(secondMostPlayed);
        store.save(mostPlayed);

        assertThat(store.mostPlayed(2)).containsExactly(mostPlayed, secondMostPlayed);
    }
}
