package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.PlayerStats;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerStatsTest {

    @Test
    void addsEachGameToItsOutcomeAndDuration() {
        PlayerStats stats = PlayerStats.empty("ana")
                .withGame(Outcome.WIN, 100)
                .withGame(Outcome.DRAW, 50)
                .withGame(Outcome.LOSS, 30)
                .withGame(Outcome.WIN, 20);

        assertThat(stats).isEqualTo(new PlayerStats("ana", 4, 2, 1, 1, 200));
    }

    @Test
    void givesTheRoundedWinPercentageAndAverageDuration() {
        PlayerStats stats = new PlayerStats("ana", 3, 2, 0, 1, 100);

        assertThat(stats.winPercentage()).isEqualTo(67);
        assertThat(stats.averageDurationSeconds()).isEqualTo(33);
    }

    @Test
    void givesZerosToAPlayerWithoutGames() {
        PlayerStats stats = PlayerStats.empty("ana");

        assertThat(stats.winPercentage()).isZero();
        assertThat(stats.averageDurationSeconds()).isZero();
    }
}
