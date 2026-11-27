package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;

class FileGameStoreTest {
    @TempDir
    File root;

    @Test
    void savesAndLoadsAGameCreatingItsFolders() {
        GameStore store = new FileGameStore(root);

        store.save("0c4f1e2a-game", "{\"id\":\"0c4f1e2a-game\"}");

        assertThat(store.load("0c4f1e2a-game")).isEqualTo("{\"id\":\"0c4f1e2a-game\"}");
    }

    @Test
    void savingAgainReplacesTheGame() {
        GameStore store = new FileGameStore(root);

        store.save("0c4f1e2a-game", "first");
        store.save("0c4f1e2a-game", "second");

        assertThat(store.load("0c4f1e2a-game")).isEqualTo("second");
    }
}
