package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.InMemoryDatamart;
import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.operations.support.OpeningStatsProjection;
import software.ulpgc.chess.architecture.ports.Projection;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.DatalakeEvents.*;

class OpeningStatsProjectionTest {
    private final InMemoryDatamart datamart = new InMemoryDatamart();
    private final List<Projection> projections = List.of(new GameFactProjection(datamart), new OpeningStatsProjection(datamart, datamart));

    @Test
    void countsEachResultUnderTheFirstMovesOfTheGame() {
        apply(created("g1", "ana"), joined("g1", "luis", 0), moved("g1", "e2", "e4"), moved("g1", "e7", "e5"), moved("g1", "g1", "f3"), wonBy("g1", "ana", 60),
                created("g2", "eva"), joined("g2", "ana", 0), moved("g2", "e2", "e4"), moved("g2", "e7", "e5"), drawn("g2", 60),
                created("g3", "luis"), joined("g3", "eva", 0), moved("g3", "d2", "d4"), moved("g3", "d7", "d5"), wonBy("g3", "eva", 60));

        assertThat(datamart.openingStatsOf("e2e4 e7e5")).isEqualTo(new OpeningStats("e2e4 e7e5", 2, 1, 1, 0));
        assertThat(datamart.openingStatsOf("d2d4 d7d5")).isEqualTo(new OpeningStats("d2d4 d7d5", 1, 0, 0, 1));
    }

    @Test
    void doesNotCountAGameThatEndedBeforeItsOpening() {
        apply(created("g1", "ana"), joined("g1", "luis", 0), moved("g1", "e2", "e4"), wonBy("g1", "ana", 30));

        assertThat(datamart.openingStatsOf("e2e4")).isEqualTo(OpeningStats.empty("e2e4"));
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
