package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.GameResult;
import software.ulpgc.chess.architecture.model.OpeningStats;

import static org.assertj.core.api.Assertions.assertThat;

class OpeningStatsTest {

    @Test
    void addsEachGameToItsResult() {
        OpeningStats stats = OpeningStats.empty("e2e4 e7e5")
                .withGame(GameResult.WHITE_WINS)
                .withGame(GameResult.DRAW)
                .withGame(GameResult.BLACK_WINS)
                .withGame(GameResult.WHITE_WINS);

        assertThat(stats).isEqualTo(new OpeningStats("e2e4 e7e5", 4, 2, 1, 1));
    }
}
