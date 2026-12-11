package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.operations.ListOpeningStatsOperation;
import software.ulpgc.chess.architecture.operations.ProcessDatalakeOperation;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.operations.support.OpeningStatsProjection;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.DatalakeEvents.*;

class ListOpeningStatsOperationTest {
    private final InMemoryDatamart datamart = new InMemoryDatamart();
    private final FakeEventReader reader = new FakeEventReader()
            .append("game/2026-12-11.jsonl", created("g1", "ana"), joined("g1", "luis", 0), moved("g1", "e2", "e4"), moved("g1", "e7", "e5"), drawn("g1", 60));
    private final ProcessDatalakeOperation processing = new ProcessDatalakeOperation(
            reader, new InMemoryOffsetStore(), List.of(new GameFactProjection(datamart), new OpeningStatsProjection(datamart, datamart)));
    private final Operation operation = new ListOpeningStatsOperation(processing, datamart, new PlainStatsSerializer());

    @Test
    void processesThePendingEventsBeforeAnswering() {
        Operation.Output output = operation.execute(FakeInput.empty());

        assertThat(output).isEqualTo(Operation.Output.ok(List.of(new OpeningStats("e2e4 e7e5", 1, 0, 1, 0)).toString()));
    }

    @Test
    void listsOnlyTheMostPlayedOpeningsFromMostToLeast() {
        for (int played = 1; played <= ListOpeningStatsOperation.shownOpenings + 2; played++) {
            datamart.save(new OpeningStats("opening-" + played, played, played, 0, 0));
        }

        List<OpeningStats> expected = new ArrayList<>();
        for (int played = ListOpeningStatsOperation.shownOpenings + 2; played > 2; played--) {
            expected.add(new OpeningStats("opening-" + played, played, played, 0, 0));
        }
        assertThat(operation.execute(FakeInput.empty())).isEqualTo(Operation.Output.ok(expected.toString()));
    }
}
