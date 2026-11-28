package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveGameOperationTest {
    private final GameStore store = new InMemoryGameStore();
    private final Operation retrieve = new RetrieveGameOperation(store);

    @Test
    void returnsTheStoredGame() {
        String json = GameJson.serializer().serialize(Game.waiting("game-1", "player-1"));
        store.save("game-1", json);

        assertThat(retrieve.execute(FakeInput.withPathParam("id", "game-1"))).isEqualTo(Operation.Output.ok(json));
    }

    @Test
    void answersNotFoundForAnUnknownGame() {
        assertThat(retrieve.execute(FakeInput.withPathParam("id", "missing")))
                .isEqualTo(Operation.Output.notFound(RetrieveGameOperation.notFoundReason));
    }
}
