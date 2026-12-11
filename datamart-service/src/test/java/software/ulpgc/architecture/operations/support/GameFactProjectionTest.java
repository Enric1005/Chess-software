package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.InMemoryDatamart;
import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.model.GameResult;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.ports.Projection;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.DatalakeEvents.*;

class GameFactProjectionTest {
    private final InMemoryDatamart datamart = new InMemoryDatamart();
    private final Projection projection = new GameFactProjection(datamart);

    @Test
    void followsAGameFromItsCreationToItsEnd() {
        apply(created("g1", "ana"), joined("g1", "luis", 10), moved("g1", "e2", "e4"), moved("g1", "e7", "e5"), wonBy("g1", "luis", 70));

        assertThat(datamart.find("g1")).contains(new GameFact("g1", "ana", Optional.of("luis"), Optional.of(start.plusSeconds(10)),
                Optional.of(start.plusSeconds(70)), Optional.of(GameResult.BLACK_WINS), List.of("e2e4", "e7e5")));
    }

    @Test
    void writesThePromotionAfterTheMove() {
        apply(created("g1", "ana"), joined("g1", "luis", 0), promoted("g1", "a7", "a8", "q"));

        assertThat(datamart.find("g1").orElseThrow().openingMoves()).containsExactly("a7a8q");
    }

    @Test
    void ignoresEventsOfGamesItNeverSawCreated() {
        apply(joined("g1", "luis", 0), moved("g1", "e2", "e4"), drawn("g1", 10));

        assertThat(datamart.find("g1")).isEmpty();
    }

    @Test
    void ignoresEventsThatAreNotAboutGames() {
        apply(new DatalakeEvent("SessionStarted", start, Map.of("playerId", "ana", "role", "PLAYER")));

        assertThat(datamart.find("ana")).isEmpty();
    }

    private void apply(DatalakeEvent... events) {
        for (DatalakeEvent event : events) {
            projection.apply(event);
        }
    }
}
