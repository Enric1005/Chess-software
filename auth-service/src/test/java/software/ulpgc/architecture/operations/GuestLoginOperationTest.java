package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.model.events.SessionStarted;
import software.ulpgc.chess.architecture.operations.GuestLoginOperation;
import software.ulpgc.chess.architecture.operations.support.SessionStarter;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class GuestLoginOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private final InMemorySessionStore store = new InMemorySessionStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();

    @Test
    void createsAGuestWithASessionThatNeverExpires() {
        assertThat(enter(new FakePlayerDirectory())).isEqualTo(Operation.Output.created("token-1"));
        assertThat(store.find("token-1")).contains(Session.ofGuest("token-1", "guest-1"));
        assertThat(publisher.published()).containsExactly(new SessionStarted(null, "guest-1", Role.PLAYER, now));
    }

    @Test
    void doesNotStartWhenThePlayersDoNotAnswer() {
        assertThat(enter(new StoppedPlayerDirectory())).isEqualTo(Operation.Output.unavailable(GuestLoginOperation.unavailableReason));
        assertThat(store.find("token-1")).isEmpty();
        assertThat(publisher.published()).isEmpty();
    }

    private Operation.Output enter(PlayerDirectory players) {
        return new GuestLoginOperation(players, () -> "token-1", new SessionStarter(store, publisher, () -> now), Session::token)
                .execute(FakeInput.empty());
    }
}
