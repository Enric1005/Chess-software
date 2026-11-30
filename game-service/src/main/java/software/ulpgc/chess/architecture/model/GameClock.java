package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public record GameClock(Optional<Duration> limit, Duration whiteRemaining, Duration blackRemaining,
                        Optional<Instant> turnStartedAt) {
    public static final Duration defaultLimit = Duration.ofMinutes(10);
    public static final Duration inactivityLimit = Duration.ofHours(24);

    public static GameClock limitedTo(Duration limit) {
        return new GameClock(Optional.of(limit), limit, limit, Optional.empty());
    }

    public static GameClock unlimited() {
        return new GameClock(Optional.empty(), Duration.ZERO, Duration.ZERO, Optional.empty());
    }

    public boolean isLimited() {
        return limit.isPresent();
    }

    public GameClock startedAt(Instant now) {
        return new GameClock(limit, whiteRemaining, blackRemaining, Optional.of(now));
    }

    public GameClock afterMoveBy(Color mover, Instant now) {
        return new GameClock(limit, remainingOf(Color.White, mover, now), remainingOf(Color.Black, mover, now), Optional.of(now));
    }

    public GameClock readAt(Color sideToMove, Instant now) {
        return new GameClock(limit, remainingOf(Color.White, sideToMove, now), remainingOf(Color.Black, sideToMove, now), turnStartedAt.map(start -> now));
    }

    public boolean hasRunOut(Color sideToMove, Instant now) {
        return isLimited() && remainingOf(sideToMove, sideToMove, now).isZero();
    }

    public boolean isInactive(Instant now) {
        if (isLimited() || turnStartedAt.isEmpty()) return false;
        return Duration.between(turnStartedAt.get(), now).compareTo(inactivityLimit) >= 0;
    }

    private Duration remainingOf(Color color, Color sideToMove, Instant now) {
        Duration stored = color == Color.White ? whiteRemaining : blackRemaining;
        if (!isLimited() || color != sideToMove || turnStartedAt.isEmpty()) return stored;
        return atLeastZero(stored.minus(Duration.between(turnStartedAt.get(), now)));
    }

    private Duration atLeastZero(Duration duration) {
        return duration.isNegative() ? Duration.ZERO : duration;
    }
}
