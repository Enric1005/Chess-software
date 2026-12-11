package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.operations.ProcessDatalakeOperation;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.operations.support.OpeningStatsProjection;
import software.ulpgc.chess.architecture.operations.support.PlayerStatsProjection;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.Projection;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.DatalakeEvents.*;

class ProcessDatalakeOperationTest {
    private static final String firstDay = "game/2026-12-10.jsonl";
    private static final String secondDay = "game/2026-12-11.jsonl";

    private final FakeEventReader reader = new FakeEventReader()
            .append(firstDay, created("g1", "ana"), joined("g1", "luis", 0), moved("g1", "e2", "e4"), moved("g1", "e7", "e5"))
            .append(secondDay, wonBy("g1", "ana", 600), created("g2", "luis"), joined("g2", "ana", 0));

    @Test
    void appliesEveryPendingEventAndRemembersWhereItStopped() {
        InMemoryOffsetStore offsets = new InMemoryOffsetStore();
        InMemoryDatamart datamart = new InMemoryDatamart();

        int processed = processingWith(offsets, datamart).processPending();

        assertThat(processed).isEqualTo(7);
        assertThat(offsets.lastLine(firstDay)).isEqualTo(4);
        assertThat(offsets.lastLine(secondDay)).isEqualTo(3);
        assertThat(datamart.playerStatsOf("ana")).isEqualTo(new PlayerStats("ana", 1, 1, 0, 0, 600));
    }

    @Test
    void processesOnlyTheEventsAddedSinceTheLastPass() {
        InMemoryOffsetStore offsets = new InMemoryOffsetStore();
        InMemoryDatamart datamart = new InMemoryDatamart();
        ProcessDatalakeOperation processing = processingWith(offsets, datamart);
        processing.processPending();

        reader.append(secondDay, moved("g2", "d2", "d4"), moved("g2", "d7", "d5"), drawn("g2", 120));
        int processed = processing.processPending();

        assertThat(processed).isEqualTo(3);
        assertThat(datamart.playerStatsOf("ana")).isEqualTo(new PlayerStats("ana", 2, 1, 1, 0, 720));
        assertThat(datamart.openingStatsOf("d2d4 d7d5")).isEqualTo(new OpeningStats("d2d4 d7d5", 1, 0, 1, 0));
    }

    @Test
    void doesNothingWhenThereIsNothingPending() {
        ProcessDatalakeOperation processing = processingWith(new InMemoryOffsetStore(), new InMemoryDatamart());
        processing.processPending();

        assertThat(processing.processPending()).isZero();
    }

    @Test
    void reprocessingFromEmptyViewsAndOffsetsGivesTheSameResult() {
        InMemoryDatamart incremental = new InMemoryDatamart();
        ProcessDatalakeOperation processing = processingWith(new InMemoryOffsetStore(), incremental);
        processing.processPending();
        reader.append(secondDay, drawn("g2", 120));
        processing.processPending();

        InMemoryDatamart reprocessed = new InMemoryDatamart();
        processingWith(new InMemoryOffsetStore(), reprocessed).processPending();

        assertThat(reprocessed.playerStatsOf("ana")).isEqualTo(incremental.playerStatsOf("ana"));
        assertThat(reprocessed.playerStatsOf("luis")).isEqualTo(incremental.playerStatsOf("luis"));
        assertThat(reprocessed.openingStatsOf("e2e4 e7e5")).isEqualTo(incremental.openingStatsOf("e2e4 e7e5"));
        assertThat(reprocessed.find("g2")).isEqualTo(incremental.find("g2"));
    }

    @Test
    void answersHowManyEventsItProcessed() {
        Operation.Output output = processingWith(new InMemoryOffsetStore(), new InMemoryDatamart()).execute(FakeInput.empty());

        assertThat(output).isEqualTo(Operation.Output.ok("{\"processedEvents\":7}"));
    }

    private ProcessDatalakeOperation processingWith(InMemoryOffsetStore offsets, InMemoryDatamart datamart) {
        List<Projection> projections = List.of(
                new GameFactProjection(datamart), new PlayerStatsProjection(datamart, datamart), new OpeningStatsProjection(datamart, datamart));
        return new ProcessDatalakeOperation(reader, offsets, projections);
    }
}
