package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public record PlayerCreated(String playerId, String accountId, Instant occurredAt) implements DomainEvent {
}
