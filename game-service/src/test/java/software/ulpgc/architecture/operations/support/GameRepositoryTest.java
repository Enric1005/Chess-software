package software.ulpgc.architecture.operations.support;

import java.util.Optional;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.architecture.operations.InMemoryGameStore;
import software.ulpgc.architecture.operations.GameJson;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.ConcurrentGameUpdateException;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameRepositoryTest {
    private final GameStore store = new InMemoryGameStore();
    private final GameRepository games = GameJson.repository(store);

    @Test
    void savesTheGameAsJsonAndReturnsThatJson() {
        String json = games.save(Game.waiting("game-1", "white-1"));

        assertThat(store.load("game-1")).contains(json);
        assertThat(json).isEqualTo(GameJson.serializer().serialize(Game.waiting("game-1", "white-1")));
    }

    @Test
    void findsASavedGameOrNothing() {
        games.save(Game.waiting("game-1", "white-1"));

        assertThat(games.find("game-1")).contains(Game.waiting("game-1", "white-1"));
        assertThat(games.find("missing")).isEmpty();
    }

    @Test
    void findsEveryGameOrOnlyThoseInAStatus() {
        Game waiting = Game.waiting("game-1", "white-1");
        Game playing = Game.waiting("game-2", "white-2").joinedBy("black-2", Instant.parse("2026-12-01T12:00:00Z"));
        games.save(waiting);
        games.save(Game.waiting("game-2", "white-2"));
        games.save(playing);

        assertThat(games.findAll()).containsExactly(waiting, playing);
        assertThat(games.findIn(GameStatus.WAITING)).isEqualTo(List.of(waiting));
        assertThat(games.findIn(GameStatus.IN_PROGRESS)).isEqualTo(List.of(playing));
    }

    @Test
    void savingAChangeOverAnOutdatedGameFails() {
        Game waiting = Game.waiting("game-1", "white-1");
        games.save(waiting);
        games.save(waiting.joinedBy("black-1", Instant.parse("2026-12-01T12:00:00Z")));

        assertThatThrownBy(() -> games.save(waiting.joinedBy("black-2", Instant.parse("2026-12-01T12:00:01Z"))))
                .isInstanceOf(ConcurrentGameUpdateException.class);
        assertThat(games.find("game-1").get().blackPlayerId()).contains("black-1");
    }

    @Test
    void findsAGameByTheCodeOfItsRoom() {
        GameRepository codes = GameJson.repository(new InMemoryGameStore());
        Game privateRoom = Game.waiting("game-9", "white-1", GameClock.unlimited(), new Room(Optional.empty(), Optional.of("K7P2QX")));
        codes.save(privateRoom);

        assertThat(codes.findByCode("K7P2QX")).contains(privateRoom);
        assertThat(codes.findByCode("ZZZZZZ")).isEmpty();
    }
}
