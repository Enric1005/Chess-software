package software.ulpgc.chess.architecture.model.events;

import java.time.Instant;

public record GameEnded(String gameId, String status, String winnerPlayerId, Instant occurredAt) implements DomainEvent {
}
