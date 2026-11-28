package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public record MoveMade(String gameId, String playerId, String from, String to, String promotion, String fenAfter,
                       Instant occurredAt) implements DomainEvent {
}
