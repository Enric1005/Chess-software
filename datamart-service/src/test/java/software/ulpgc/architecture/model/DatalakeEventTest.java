package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.DatalakeEvent;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DatalakeEventTest {
    private static final Instant noon = Instant.parse("2026-12-11T12:00:00Z");

    @Test
    void givesTheValueOfAPresentField() {
        DatalakeEvent event = new DatalakeEvent("GameCreated", noon, Map.of("gameId", "g1"));

        assertThat(event.field("gameId")).contains("g1");
    }

    @Test
    void givesNothingForAMissingField() {
        DatalakeEvent event = new DatalakeEvent("MoveMade", noon, Map.of("from", "e2"));

        assertThat(event.field("promotion")).isEmpty();
    }

    @Test
    void givesTheTextOfARequiredField() {
        DatalakeEvent event = new DatalakeEvent("GameCreated", noon, Map.of("gameId", "g1"));

        assertThat(event.text("gameId")).isEqualTo("g1");
    }

    @Test
    void keepsItsOwnCopyOfTheData() {
        Map<String, String> data = new HashMap<>(Map.of("gameId", "g1"));
        DatalakeEvent event = new DatalakeEvent("GameCreated", noon, data);

        data.put("gameId", "g2");

        assertThat(event.field("gameId")).contains("g1");
    }
}
