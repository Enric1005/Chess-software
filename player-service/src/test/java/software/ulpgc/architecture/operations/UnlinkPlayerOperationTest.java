package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.operations.UnlinkPlayerOperation;
import software.ulpgc.chess.architecture.operations.RetrievePlayerOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class UnlinkPlayerOperationTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final Operation operation = new UnlinkPlayerOperation(store, Player::username);

    @Test
    void removesTheAccountAndKeepsTheUsernameReserved() {
        Player player = Player.registered("player-1", "ana", "account-1");
        store.add(player);

        assertThat(operation.execute(FakeInput.withPathParam("id", "player-1"))).isEqualTo(Operation.Output.ok("ana"));
        assertThat(store.find("player-1")).contains(player.unlinked());
        assertThat(store.add(Player.registered("player-2", "ana", "account-2"))).isFalse();
    }

    @Test
    void anUnknownPlayerIsNotFound() {
        assertThat(operation.execute(FakeInput.withPathParam("id", "player-1")))
                .isEqualTo(Operation.Output.notFound(RetrievePlayerOperation.notFoundReason));
    }
}
