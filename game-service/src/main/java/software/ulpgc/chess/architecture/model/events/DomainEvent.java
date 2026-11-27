package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredAt();

    default String type() {
        return getClass().getSimpleName();
    }
}
