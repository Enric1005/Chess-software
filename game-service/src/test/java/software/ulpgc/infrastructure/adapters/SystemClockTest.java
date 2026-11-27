package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SystemClockTest {

    @Test
    void returnsTheCurrentInstant() {
        Clock clock = new SystemClock();
        Instant before = Instant.now();

        Instant now = clock.now();

        assertThat(now).isBetween(before, Instant.now());
    }
}
