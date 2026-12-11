package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.InMemoryDatamart;
import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.operations.support.PlayerStatsProjection;
import software.ulpgc.chess.architecture.ports.Projection;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.DatalakeEvents.*;

class PlayerStatsProjectionTest {
    private final InMemoryDatamart datamart = new InMemoryDatamart();
    private final List<Projection> projections = List.of(new GameFactProjection(datamart), new PlayerStatsProjection(datamart, datamart));

    @Test
    void countsAWinForTheWinnerAndALossForTheOpponent() {
        apply(created("g1", "ana"), joined("g1", "luis", 0), wonBy("g1", "ana", 300));

        assertThat(datamart.playerStatsOf("ana")).isEqualTo(new PlayerStats("ana", 1, 1, 0, 0, 300));
        assertThat(datamart.playerStatsOf("luis")).isEqualTo(new PlayerStats("luis", 1, 0, 0, 1, 300));
    }

    @Test
    void addsUpEveryGameOfAPlayer() {
        apply(created("g1", "ana"), joined("g1", "luis", 0), wonBy("g1", "ana", 100),
                created("g2", "luis"), joined("g2", "ana", 0), drawn("g2", 50),
                created("g3", "eva"), joined("g3", "ana", 10), wonBy("g3", "eva", 40));

        assertThat(datamart.playerStatsOf("ana")).isEqualTo(new PlayerStats("ana", 3, 1, 1, 1, 180));
    }

    @Test
    void doesNotCountARoomAbandonedBeforeAnyoneJoined() {
        apply(created("g1", "ana"), abandoned("g1"));

        assertThat(datamart.playerStatsOf("ana")).isEqualTo(PlayerStats.empty("ana"));
    }

    private void apply(DatalakeEvent... events) {
        for (DatalakeEvent event : events) {
            applyToEach(event);
        }
    }

    private void applyToEach(DatalakeEvent event) {
        for (Projection projection : projections) {
            projection.apply(event);
        }
    }
}
