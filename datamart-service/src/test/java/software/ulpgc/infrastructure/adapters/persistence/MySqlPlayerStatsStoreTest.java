package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.ports.PlayerStatsStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlPlayerStatsStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlPlayerStatsStoreTest {
    private final MySqlDatabase database =
            new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
    private final PlayerStatsStore store = new MySqlPlayerStatsStore(database).createTableIfMissing();
    private final String playerId = "Test_" + UUID.randomUUID();

    @AfterEach
    void removeTestStats() {
        database.run(connection -> connection.prepareStatement("DELETE FROM player_stats WHERE player_id LIKE 'Test\\_%'").executeUpdate());
    }

    @Test
    void givesEmptyStatsToAPlayerWithoutGames() {
        assertThat(store.playerStatsOf(playerId)).isEqualTo(PlayerStats.empty(playerId));
    }

    @Test
    void replacesTheStatsWithTheLatestOnes() {
        store.save(new PlayerStats(playerId, 1, 1, 0, 0, 120));
        store.save(new PlayerStats(playerId, 2, 1, 1, 0, 300));

        assertThat(store.playerStatsOf(playerId)).isEqualTo(new PlayerStats(playerId, 2, 1, 1, 0, 300));
    }
}
