package software.ulpgc.chess.architecture.model.events;

import software.ulpgc.chess.architecture.model.Role;

import java.time.Instant;

public record SessionEnded(String accountId, String playerId, Role role, Instant occurredAt) implements DomainEvent {
}
