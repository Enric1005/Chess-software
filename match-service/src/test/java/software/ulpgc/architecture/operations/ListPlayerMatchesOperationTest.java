package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.ListPlayerMatchesOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ListPlayerMatchesOperationTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();

    @Test
    void listsTheMatchesOfThePlayerWithTheLatestFirst() {
        store.add(Matches.matchOf("game-1", "ana", "luis", Instant.parse("2026-12-09T10:00:00Z")));
        store.add(Matches.matchOf("game-2", "eva", "ana", Instant.parse("2026-12-09T11:00:00Z")));
        store.add(Matches.matchOf("game-3", "eva", "luis", Instant.parse("2026-12-09T12:00:00Z")));

        assertThat(list(FakeInput.withQueryParam("playerId", "ana"))).isEqualTo(Operation.Output.ok("game-2,game-1"));
    }

    @Test
    void aPlayerWithoutMatchesHasAnEmptyList() {
        assertThat(list(FakeInput.withQueryParam("playerId", "ana"))).isEqualTo(Operation.Output.ok(""));
    }

    @Test
    void asksWhichPlayer() {
        Operation.Output missing = Operation.Output.badRequest(ListPlayerMatchesOperation.missingPlayerReason);

        assertThat(list(FakeInput.empty())).isEqualTo(missing);
        assertThat(list(FakeInput.withQueryParam("playerId", "  "))).isEqualTo(missing);
    }

    private Operation.Output list(FakeInput input) {
        return new ListPlayerMatchesOperation(store, new SummarySerializer()).execute(input);
    }
}
