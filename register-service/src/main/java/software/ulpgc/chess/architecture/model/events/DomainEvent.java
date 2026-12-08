package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public sealed interface DomainEvent permits AccountCreated {
    Instant occurredAt();

    default String type() {
        return getClass().getSimpleName();
    }
}
