package software.ulpgc.infrastructure.adapters.persistence;

import java.util.Optional;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.architecture.operations.GameJson;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.ConcurrentGameUpdateException;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlGameStore;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlGameStoreTest {
    private final GameSerializer serializer = GameJson.serializer();
    private final Instant now = Instant.parse("2026-12-01T12:00:00Z");
    private GameStore store;
    private Game waiting;

    @BeforeEach
    void connect() {
        store = new MySqlGameStore(new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD")))
                .createTableIfMissing();
        waiting = Game.waiting(UUID.randomUUID().toString(), "white-1");
    }

    @Test
    void savesANewGameAndLoadsIt() {
        saveIn(store, waiting);

        assertThat(store.load(waiting.id())).contains(serializer.serialize(waiting));
        assertThat(store.loadAll()).contains(serializer.serialize(waiting));
    }

    @Test
    void loadingAnUnknownGameIsEmpty() {
        assertThat(store.load(waiting.id())).isEmpty();
    }

    @Test
    void savesEachNextVersion() {
        Game joined = waiting.joinedBy("black-1", now);
        Game resigned = joined.endedAs(GameStatus.RESIGNED);
        saveIn(store, waiting);
        saveIn(store, joined);
        saveIn(store, resigned);

        assertThat(store.load(waiting.id())).contains(serializer.serialize(resigned));
    }

    @Test
    void loadsOnlyTheGamesInAStatus() {
        saveIn(store, waiting);

        assertThat(store.loadIn(GameStatus.WAITING)).contains(serializer.serialize(waiting));
        assertThat(store.loadIn(GameStatus.IN_PROGRESS)).doesNotContain(serializer.serialize(waiting));
    }

    @Test
    void rejectsAChangeMadeFromAnOldVersion() {
        Game joined = waiting.joinedBy("black-1", now);
        saveIn(store, waiting);
        saveIn(store, joined);

        assertThatThrownBy(() -> saveIn(store, waiting.joinedBy("black-2", now)))
                .isInstanceOf(ConcurrentGameUpdateException.class);
        assertThat(store.load(waiting.id())).contains(serializer.serialize(joined));
    }

    @Test
    void rejectsCreatingAGameThatAlreadyExists() {
        saveIn(store, waiting);

        assertThatThrownBy(() -> saveIn(store, waiting)).isInstanceOf(ConcurrentGameUpdateException.class);
    }

    private void saveIn(GameStore target, Game game) {
        target.save(game, serializer.serialize(game));
    }

    @Test
    void findsARoomByItsCode() {
        String code = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Game privateRoom = Game.waiting(UUID.randomUUID().toString(), "white-1", GameClock.unlimited(), new Room(Optional.of("Sala"), Optional.of(code)));
        saveIn(store, privateRoom);

        assertThat(store.loadByCode(code)).contains(serializer.serialize(privateRoom));
        assertThat(store.loadByCode("------")).isEmpty();
    }
}
