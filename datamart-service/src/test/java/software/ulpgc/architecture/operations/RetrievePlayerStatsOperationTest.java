package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.operations.ProcessDatalakeOperation;
import software.ulpgc.chess.architecture.operations.RetrievePlayerStatsOperation;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.operations.support.PlayerStatsProjection;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.DatalakeEvents.*;

class RetrievePlayerStatsOperationTest {
    private final InMemoryDatamart datamart = new InMemoryDatamart();
    private final FakeEventReader reader = new FakeEventReader()
            .append("game/2026-12-11.jsonl", created("g1", "ana"), joined("g1", "luis", 0), wonBy("g1", "ana", 90));
    private final ProcessDatalakeOperation processing = new ProcessDatalakeOperation(
            reader, new InMemoryOffsetStore(), List.of(new GameFactProjection(datamart), new PlayerStatsProjection(datamart, datamart)));
    private final Operation operation = new RetrievePlayerStatsOperation(processing, datamart, new PlainStatsSerializer());

    @Test
    void processesThePendingEventsBeforeAnswering() {
        Operation.Output output = operation.execute(FakeInput.withPathParam("id", "ana"));

        assertThat(output).isEqualTo(Operation.Output.ok(new PlayerStats("ana", 1, 1, 0, 0, 90).toString()));
    }

    @Test
    void answersEmptyStatsForAPlayerWithoutGames() {
        Operation.Output output = operation.execute(FakeInput.withPathParam("id", "eva"));

        assertThat(output).isEqualTo(Operation.Output.ok(PlayerStats.empty("eva").toString()));
    }
}
