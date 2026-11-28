package software.ulpgc.architecture.model.events;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.model.events.GameCreated;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventTest {

    @Test
    void typeIsTheNameOfTheEventRecord() {
        DomainEvent event = new GameCreated("game-1", "player-1", Instant.parse("2026-11-24T10:00:00Z"));

        assertThat(event.type()).isEqualTo("GameCreated");
    }
}
