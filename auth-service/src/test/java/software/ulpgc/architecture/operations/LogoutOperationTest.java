package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.model.events.SessionEnded;
import software.ulpgc.chess.architecture.operations.LogoutOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class LogoutOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private final InMemorySessionStore store = new InMemorySessionStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();

    @Test
    void removesTheSessionAndPublishesItWithoutTheToken() {
        store.add(Session.ofGuest("token-1", "guest-1"));

        assertThat(logout()).isEqualTo(Operation.Output.noContent());
        assertThat(store.find("token-1")).isEmpty();
        assertThat(publisher.published()).containsExactly(new SessionEnded(null, "guest-1", Role.PLAYER, now));
    }

    @Test
    void closingAnUnknownSessionChangesNothing() {
        assertThat(logout()).isEqualTo(Operation.Output.noContent());
        assertThat(publisher.published()).isEmpty();
    }

    private Operation.Output logout() {
        return new LogoutOperation(store, publisher, () -> now).execute(FakeInput.withPathParam("token", "token-1"));
    }
}
