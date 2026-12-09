package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchResult;
import software.ulpgc.chess.architecture.model.events.MatchArchived;
import software.ulpgc.chess.architecture.operations.ArchiveMatchOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ArchiveMatchOperationTest {
    private static final Instant now = Instant.parse("2026-12-09T12:00:00Z");
    private static final Match match = Matches.matchOf("game-1", "white-1", "black-1", Instant.parse("2026-12-09T11:00:00Z"));
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();

    @Test
    void archivesAFinishedMatchAndPublishesIt() {
        assertThat(archive(Optional.of(match))).isEqualTo(Operation.Output.created("game-1 with 1 moves"));
        assertThat(store.find("game-1")).contains(match);
        assertThat(publisher.published()).containsExactly(
                new MatchArchived("game-1", "white-1", "black-1", MatchResult.WHITE_WINS, EndReason.RESIGNED, 1, now));
    }

    @Test
    void archivingTheSameMatchTwiceKeepsTheFirstOne() {
        archive(Optional.of(match));
        Match repeated = Matches.matchOf("game-1", "white-1", "black-1", Instant.parse("2026-12-09T11:30:00Z"));

        assertThat(archive(Optional.of(repeated))).isEqualTo(Operation.Output.ok("game-1 with 1 moves"));
        assertThat(store.find("game-1")).contains(match);
        assertThat(publisher.published()).hasSize(1);
    }

    @Test
    void rejectsAnIncompleteMatch() {
        assertThat(archive(Optional.empty())).isEqualTo(Operation.Output.badRequest(ArchiveMatchOperation.invalidMatchReason));
        assertThat(publisher.published()).isEmpty();
    }

    private Operation.Output archive(Optional<Match> deserialized) {
        return new ArchiveMatchOperation(store, body -> deserialized, new SummarySerializer(), publisher, () -> now).execute(FakeInput.withBody("{}"));
    }
}
