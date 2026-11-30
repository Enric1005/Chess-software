package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class GameClockTest {
    private static final Instant start = Instant.parse("2026-11-28T12:00:00Z");

    private final GameClock fiveMinutes = GameClock.limitedTo(Duration.ofMinutes(5)).startedAt(start);

    @Test
    void movingDiscountsOnlyTheTimeOfTheMover() {
        GameClock afterWhite = fiveMinutes.afterMoveBy(Color.White, start.plusSeconds(20));

        assertThat(afterWhite.whiteRemaining()).isEqualTo(Duration.ofSeconds(280));
        assertThat(afterWhite.blackRemaining()).isEqualTo(Duration.ofMinutes(5));
        assertThat(afterWhite.turnStartedAt()).contains(start.plusSeconds(20));
    }

    @Test
    void readingShowsTheRemainingTimeOfTheSideToMoveWithoutLosingTheOther() {
        GameClock read = fiveMinutes.readAt(Color.White, start.plusSeconds(90));

        assertThat(read.whiteRemaining()).isEqualTo(Duration.ofSeconds(210));
        assertThat(read.blackRemaining()).isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    void timeRunsOutOnlyForTheSideToMoveAndNeverGoesBelowZero() {
        Instant late = start.plus(Duration.ofMinutes(6));

        assertThat(fiveMinutes.hasRunOut(Color.White, start.plusSeconds(299))).isFalse();
        assertThat(fiveMinutes.hasRunOut(Color.White, late)).isTrue();
        assertThat(fiveMinutes.readAt(Color.White, late).whiteRemaining()).isZero();
    }

    @Test
    void theClockDoesNotRunBeforeTheGameStarts() {
        GameClock notStarted = GameClock.limitedTo(Duration.ofMinutes(5));

        assertThat(notStarted.hasRunOut(Color.White, start.plus(Duration.ofDays(1)))).isFalse();
    }

    @Test
    void unlimitedGamesNeverRunOutButBecomeInactiveAfterADay() {
        GameClock unlimited = GameClock.unlimited().startedAt(start);

        assertThat(unlimited.isLimited()).isFalse();
        assertThat(unlimited.hasRunOut(Color.White, start.plus(Duration.ofDays(30)))).isFalse();
        assertThat(unlimited.isInactive(start.plus(Duration.ofHours(23)))).isFalse();
        assertThat(unlimited.isInactive(start.plus(GameClock.inactivityLimit))).isTrue();
    }

    @Test
    void timedGamesAreNeverConsideredInactive() {
        assertThat(fiveMinutes.isInactive(start.plus(Duration.ofDays(2)))).isFalse();
    }
}
