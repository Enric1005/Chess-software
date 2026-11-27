package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.CreateGameOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.operations.UpdateGameOperation;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class GameOperationsTest {
    private final GameStore store = new InMemoryGameStore();

    @Test
    void createUsesTheIdGeneratorAndAnswersCreated() {
        Operation create = new CreateGameOperation(store, () -> "game-1");

        Operation.Output output = create.execute(FakeInput.empty());

        assertThat(output).isEqualTo(new Operation.Output(201, "game-1"));
        assertThat(store.load("game-1")).isEmpty();
    }

    @Test
    void retrieveReadsTheGameOfThePathId() {
        store.save("game-1", "{\"id\":\"game-1\"}");

        Operation.Output output = new RetrieveGameOperation(store).execute(FakeInput.withPathParam("id", "game-1"));

        assertThat(output).isEqualTo(new Operation.Output(200, "{\"id\":\"game-1\"}"));
    }

    @Test
    void updateIsNotAvailableYet() {
        assertThat(new UpdateGameOperation().execute(FakeInput.empty()).status()).isEqualTo(501);
    }
}
