package software.ulpgc.chess.architecture.model;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public record DatalakeEvent(String type, Instant occurredAt, Map<String, String> data) {

    public DatalakeEvent {
        data = Map.copyOf(data);
    }

    public Optional<String> field(String name) {
        return Optional.ofNullable(data.get(name));
    }

    public String text(String name) {
        return field(name).orElseThrow();
    }
}
