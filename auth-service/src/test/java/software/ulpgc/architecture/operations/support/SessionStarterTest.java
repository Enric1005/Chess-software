package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.InMemorySessionStore;
import software.ulpgc.architecture.operations.RecordingEventPublisher;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.model.events.SessionStarted;
import software.ulpgc.chess.architecture.operations.support.SessionStarter;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class SessionStarterTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");

    @Test
    void savesTheSessionAndPublishesItWithoutTheToken() {
        InMemorySessionStore store = new InMemorySessionStore();
        RecordingEventPublisher publisher = new RecordingEventPublisher();
        Session session = new Session("token-1", Optional.of("account-1"), Optional.of("player-1"), Role.PLAYER, Optional.of(now));

        new SessionStarter(store, publisher, () -> now).start(session);

        assertThat(store.find("token-1")).contains(session);
        assertThat(publisher.published()).containsExactly(new SessionStarted("account-1", "player-1", Role.PLAYER, now));
    }
}
