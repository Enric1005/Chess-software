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

        assertThat(store.load("0c4f1e2a-game")).contains("{\"id\":\"0c4f1e2a-game\"}");
    }

    @Test
    void savingAgainReplacesTheGame() {
        GameStore store = new FileGameStore(root);

        store.save("0c4f1e2a-game", "first");
        store.save("0c4f1e2a-game", "second");

        assertThat(store.load("0c4f1e2a-game")).contains("second");
    }

    @Test
    void loadingAnUnknownGameIsEmpty() {
        assertThat(new FileGameStore(root).load("missing-game")).isEmpty();
    }

    @Test
    void loadsEveryStoredGame() {
        GameStore store = new FileGameStore(root);

        store.save("0c4f1e2a-first", "first");
        store.save("9b8e7d6c-second", "second");

        assertThat(store.loadAll()).containsExactlyInAnyOrder("first", "second");
    }

    @Test
    void loadsNothingWhenTheFolderDoesNotExist() {
        assertThat(new FileGameStore(new File(root, "never-created")).loadAll()).isEmpty();
    }

    @Test
    void idsThatCannotBeGameFilesAreNotFound() {
        GameStore store = new FileGameStore(root);

        assertThat(store.load("nope")).isEmpty();
        assertThat(store.load("../../../etc/passwd")).isEmpty();
    }
}
