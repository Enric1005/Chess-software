package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.RecordingEventPublisher;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.infrastructure.adapters.DatalakeListener;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class DatalakeListenerTest {

    @Test
    void publishesEveryEventItHears() {
        RecordingEventPublisher publisher = new RecordingEventPublisher();
        GameCreated created = new GameCreated("game-1", "white-1", Instant.parse("2026-12-02T12:00:00Z"));

        new DatalakeListener(publisher).onEvent(Game.waiting("game-1", "white-1"), created);

        assertThat(publisher.published()).containsExactly(created);
    }
}
