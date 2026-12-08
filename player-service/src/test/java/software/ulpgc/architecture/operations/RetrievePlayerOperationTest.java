package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.operations.RetrievePlayerOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class RetrievePlayerOperationTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final Operation operation = new RetrievePlayerOperation(store, Player::username);

    @Test
    void returnsThePlayer() {
        store.add(Player.registered("player-1", "ana", "account-1"));

        assertThat(operation.execute(FakeInput.withPathParam("id", "player-1"))).isEqualTo(Operation.Output.ok("ana"));
    }

    @Test
    void anUnknownPlayerIsNotFound() {
        assertThat(operation.execute(FakeInput.withPathParam("id", "player-1")))
                .isEqualTo(Operation.Output.notFound(RetrievePlayerOperation.notFoundReason));
    }
}
