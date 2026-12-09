package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.RetrieveMatchOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveMatchOperationTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();

    @Test
    void returnsTheMatchWithItsMoves() {
        store.add(Matches.matchOf("game-1", "ana", "luis", Instant.parse("2026-12-09T10:00:00Z")));

        assertThat(retrieve("game-1")).isEqualTo(Operation.Output.ok("game-1 with 1 moves"));
    }

    @Test
    void anUnknownMatchIsNotFound() {
        assertThat(retrieve("game-1")).isEqualTo(Operation.Output.notFound(RetrieveMatchOperation.notFoundReason));
    }

    private Operation.Output retrieve(String gameId) {
        return new RetrieveMatchOperation(store, new SummarySerializer()).execute(FakeInput.withPathParam("id", gameId));
    }
}
