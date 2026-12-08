package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.RecordingEventPublisher;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.events.GuestCreated;
import software.ulpgc.chess.architecture.model.events.PlayerCreated;
import software.ulpgc.chess.architecture.operations.support.PlayerEvents;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerEventsTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final PlayerEvents events = new PlayerEvents(publisher, () -> now);

    @Test
    void publishesADifferentEventForPlayersAndGuests() {
        events.created(Player.registered("player-1", "ana", "account-1"));
        events.created(Player.guest("3f2a91bc-1"));

        assertThat(publisher.published()).containsExactly(
                new PlayerCreated("player-1", "account-1", now), new GuestCreated("3f2a91bc-1", now));
    }
}
