package software.ulpgc.chess.architecture.model.events;

import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.MatchResult;

import java.time.Instant;

public record MatchArchived(String gameId, String whitePlayerId, String blackPlayerId, MatchResult result,
                            EndReason endReason, int moveCount, Instant occurredAt) implements DomainEvent {
}
