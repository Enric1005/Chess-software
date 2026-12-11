package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.ports.OffsetStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlOffsetStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlOffsetStoreTest {
    private final MySqlDatabase database =
            new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
    private final OffsetStore store = new MySqlOffsetStore(database).createTableIfMissing();
    private final String file = "test-" + UUID.randomUUID() + "/2026-12-11.jsonl";

    @AfterEach
    void removeTestOffsets() {
        database.run(connection -> connection.prepareStatement("DELETE FROM offsets WHERE file LIKE 'test-%'").executeUpdate());
    }

    @Test
    void startsAtLineZeroForAFileNeverProcessed() {
        assertThat(store.lastLine(file)).isZero();
    }

    @Test
    void remembersTheLastLineSaved() {
        store.save(file, 3);

        assertThat(store.lastLine(file)).isEqualTo(3);
    }

    @Test
    void replacesThePreviousLastLine() {
        store.save(file, 3);
        store.save(file, 7);

        assertThat(store.lastLine(file)).isEqualTo(7);
    }
}
