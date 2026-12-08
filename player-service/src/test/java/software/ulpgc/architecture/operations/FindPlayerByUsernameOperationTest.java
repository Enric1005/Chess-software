package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.operations.FindPlayerByUsernameOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class FindPlayerByUsernameOperationTest {
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final Operation operation = new FindPlayerByUsernameOperation(store, Player::username);

    @Test
    void findsThePlayerIgnoringCapitalLetters() {
        store.add(Player.registered("player-1", "ana", "account-1"));

        assertThat(operation.execute(FakeInput.withQueryParam("username", "ANA"))).isEqualTo(Operation.Output.ok("ana"));
    }

    @Test
    void aFreeUsernameIsNotFound() {
        assertThat(operation.execute(FakeInput.withQueryParam("username", "ana")))
                .isEqualTo(Operation.Output.notFound(FindPlayerByUsernameOperation.notFoundReason));
    }

    @Test
    void requiresAUsername() {
        assertThat(operation.execute(FakeInput.empty()))
                .isEqualTo(Operation.Output.badRequest(FindPlayerByUsernameOperation.missingUsernameReason));
    }
}
