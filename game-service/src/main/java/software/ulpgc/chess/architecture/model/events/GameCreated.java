package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public record GameCreated(String gameId, String whitePlayerId, Instant occurredAt) implements DomainEvent {
}
