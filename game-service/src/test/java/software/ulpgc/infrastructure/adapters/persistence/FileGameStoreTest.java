package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.architecture.operations.GameJson;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;

import java.io.File;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class FileGameStoreTest {
    private final GameSerializer serializer = GameJson.serializer();
    private final Game waiting = Game.waiting("0c4f1e2a-game", "white-1");
    private final Game playing = Game.waiting("9b8e7d6c-game", "white-2").joinedBy("black-2", Instant.parse("2026-12-01T12:00:00Z"));

    @TempDir
    File root;

    @Test
    void savesAndLoadsAGameCreatingItsFolders() {
        GameStore store = storeIn(root);

        store.save(waiting, serializer.serialize(waiting));

        assertThat(store.load("0c4f1e2a-game")).contains(serializer.serialize(waiting));
    }

    @Test
    void savingAgainReplacesTheGame() {
        GameStore store = storeIn(root);
        Game joined = waiting.joinedBy("black-1", Instant.parse("2026-12-01T12:00:00Z"));

        store.save(waiting, serializer.serialize(waiting));
        store.save(joined, serializer.serialize(joined));

        assertThat(store.load("0c4f1e2a-game")).contains(serializer.serialize(joined));
    }

    @Test
    void loadingAnUnknownGameIsEmpty() {
        assertThat(storeIn(root).load("missing-game")).isEmpty();
    }

    @Test
    void loadsEveryStoredGameOrOnlyThoseInAStatus() {
        GameStore store = storeIn(root);

        store.save(waiting, serializer.serialize(waiting));
        store.save(playing, serializer.serialize(playing));

        assertThat(store.loadAll()).containsExactlyInAnyOrder(serializer.serialize(waiting), serializer.serialize(playing));
        assertThat(store.loadIn(GameStatus.IN_PROGRESS)).containsExactly(serializer.serialize(playing));
    }

    @Test
    void loadsNothingWhenTheFolderDoesNotExist() {
        assertThat(storeIn(new File(root, "never-created")).loadAll()).isEmpty();
    }

    @Test
    void idsThatCannotBeGameFilesAreNotFound() {
        GameStore store = storeIn(root);

        assertThat(store.load("nope")).isEmpty();
        assertThat(store.load("../../../etc/passwd")).isEmpty();
    }

    private GameStore storeIn(File folder) {
        return new FileGameStore(folder, GameJson.deserializer());
    }
}
