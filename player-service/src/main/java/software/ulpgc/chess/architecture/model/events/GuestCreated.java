package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public record GuestCreated(String playerId, Instant occurredAt) implements DomainEvent {
}
