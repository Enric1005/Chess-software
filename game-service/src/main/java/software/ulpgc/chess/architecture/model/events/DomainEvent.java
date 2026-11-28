package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public sealed interface DomainEvent permits GameCreated {
    Instant occurredAt();

    default String type() {
        return getClass().getSimpleName();
    }
}
