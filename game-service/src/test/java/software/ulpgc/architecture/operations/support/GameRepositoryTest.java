package software.ulpgc.architecture.operations.support;

import software.ulpgc.architecture.operations.InMemoryGameStore;
import software.ulpgc.architecture.operations.GameJson;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.GameStore;

import static org.assertj.core.api.Assertions.assertThat;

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
}
