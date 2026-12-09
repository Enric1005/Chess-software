package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public sealed interface DomainEvent permits MatchArchived {
    Instant occurredAt();

    default String type() {
        return getClass().getSimpleName();
    }
}
