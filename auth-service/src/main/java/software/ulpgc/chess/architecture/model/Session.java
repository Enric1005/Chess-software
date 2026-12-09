package software.ulpgc.chess.architecture.model;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public record Session(String token, Optional<String> accountId, Optional<String> playerId, Role role, Optional<Instant> expiresAt) {
    private static final Duration accountDuration = Duration.ofDays(7);

    public static Session ofAccount(String token, Account account, Optional<String> playerId, Instant now) {
        Instant expiresAt = now.plus(accountDuration).truncatedTo(ChronoUnit.SECONDS);
        return new Session(token, Optional.of(account.id()), playerId, account.role(), Optional.of(expiresAt));
    }

    public static Session ofGuest(String token, String playerId) {
        return new Session(token, Optional.empty(), Optional.of(playerId), Role.PLAYER, Optional.empty());
    }

    public boolean isValidAt(Instant now) {
        return expiresAt.isEmpty() || now.isBefore(expiresAt.get());
    }
}
