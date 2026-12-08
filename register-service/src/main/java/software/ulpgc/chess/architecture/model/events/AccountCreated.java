package software.ulpgc.chess.architecture.model.events;

import software.ulpgc.chess.architecture.model.Role;

import java.time.Instant;

public record AccountCreated(String accountId, Role role, Instant occurredAt) implements DomainEvent {
}
