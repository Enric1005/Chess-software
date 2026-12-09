package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.operations.RetrieveSessionOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveSessionOperationTest {
    private static final Instant started = Instant.parse("2026-12-08T10:00:00Z");
    private static final Operation.Output invalid = Operation.Output.unauthorized(RetrieveSessionOperation.invalidReason);
    private final InMemorySessionStore store = new InMemorySessionStore();

    @Test
    void returnsAValidSession() {
        store.add(Session.ofAccount("token-1", new Account("account-1", "ana", Role.PLAYER), Optional.of("player-1"), started));

        assertThat(retrieveAt(Instant.parse("2026-12-14T10:00:00Z"))).isEqualTo(Operation.Output.ok("account-1"));
    }

    @Test
    void rejectsAnExpiredSession() {
        store.add(Session.ofAccount("token-1", new Account("account-1", "ana", Role.PLAYER), Optional.of("player-1"), started));

        assertThat(retrieveAt(Instant.parse("2026-12-15T10:00:00Z"))).isEqualTo(invalid);
    }

    @Test
    void rejectsAnUnknownToken() {
        assertThat(retrieveAt(started)).isEqualTo(invalid);
    }

    private Operation.Output retrieveAt(Instant now) {
        return new RetrieveSessionOperation(store, () -> now, session -> session.accountId().orElse("guest"))
                .execute(FakeInput.withPathParam("token", "token-1"));
    }
}
