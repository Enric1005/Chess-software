package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.GameRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveGameOperationTest {
    private static final Instant now = Instant.parse("2026-11-28T12:00:00Z");

    private final GameStore store = new InMemoryGameStore();
    private final Operation retrieve = new RetrieveGameOperation(GameJson.repository(store), GameJson.serializer(), () -> now);

    @Test
    void returnsTheStoredGame() {
        Game game = Game.waiting("game-1", "player-1");
        String json = GameJson.serializer().serialize(game);
        store.save(game, json);

        assertThat(retrieve.execute(FakeInput.withPathParam("id", "game-1"))).isEqualTo(Operation.Output.ok(json));
    }

    @Test
    void answersNotFoundForAnUnknownGame() {
        assertThat(retrieve.execute(FakeInput.withPathParam("id", "missing")))
                .isEqualTo(Operation.Output.notFound(RetrieveGameOperation.notFoundReason));
    }

    @Test
    void showsTheRemainingTimeAtTheMomentWithoutChangingTheGame() {
        GameRepository games = GameJson.repository(store);
        games.save(Game.waiting("game-1", "white-1").joinedBy("black-1", now.minusSeconds(90)));

        Game shown = GameJson.deserializer().deserialize(retrieve.execute(FakeInput.withPathParam("id", "game-1")).body());

        assertThat(shown.clock().whiteRemaining()).isEqualTo(Duration.ofSeconds(510));
        assertThat(games.find("game-1").get().clock().whiteRemaining()).isEqualTo(Duration.ofMinutes(10));
    }
}
