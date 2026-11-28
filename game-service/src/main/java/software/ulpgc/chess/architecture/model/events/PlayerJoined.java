package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public record PlayerJoined(String gameId, String blackPlayerId, Instant occurredAt) implements DomainEvent {
}
