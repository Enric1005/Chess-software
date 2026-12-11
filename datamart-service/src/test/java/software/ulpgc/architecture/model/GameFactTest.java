package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.model.GameResult;
import software.ulpgc.chess.architecture.model.Outcome;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class GameFactTest {
    private static final Instant joinedAt = Instant.parse("2026-12-11T10:00:00Z");
    private static final Instant endedAt = Instant.parse("2026-12-11T10:05:30Z");
    private final GameFact started = GameFact.created("g1", "ana").joinedBy("luis", joinedAt);

    @Test
    void startsWithOnlyTheWhitePlayer() {
        GameFact fact = GameFact.created("g1", "ana");

        assertThat(fact.blackId()).isEmpty();
        assertThat(fact.wasPlayed()).isFalse();
    }

    @Test
    void keepsOnlyTheMovesOfTheOpening() {
        GameFact fact = started.withMove("e2e4").withMove("e7e5").withMove("g1f3");

        assertThat(fact.openingMoves()).containsExactly("e2e4", "e7e5");
        assertThat(fact.hasFullOpening()).isTrue();
        assertThat(fact.opening()).isEqualTo("e2e4 e7e5");
    }

    @Test
    void knowsTheResultFromTheWinner() {
        assertThat(started.endedWith(Optional.of("ana"), endedAt).result()).contains(GameResult.WHITE_WINS);
        assertThat(started.endedWith(Optional.of("luis"), endedAt).result()).contains(GameResult.BLACK_WINS);
        assertThat(started.endedWith(Optional.empty(), endedAt).result()).contains(GameResult.DRAW);
    }

    @Test
    void wasPlayedOnlyWhenItHadAnOpponentAndEnded() {
        GameFact abandonedRoom = GameFact.created("g1", "ana").endedWith(Optional.empty(), endedAt);

        assertThat(abandonedRoom.wasPlayed()).isFalse();
        assertThat(started.wasPlayed()).isFalse();
        assertThat(started.endedWith(Optional.empty(), endedAt).wasPlayed()).isTrue();
    }

    @Test
    void givesEachPlayerTheirOutcome() {
        GameFact won = started.endedWith(Optional.of("luis"), endedAt);
        GameFact drawn = started.endedWith(Optional.empty(), endedAt);

        assertThat(won.outcomeFor("luis")).isEqualTo(Outcome.WIN);
        assertThat(won.outcomeFor("ana")).isEqualTo(Outcome.LOSS);
        assertThat(drawn.outcomeFor("ana")).isEqualTo(Outcome.DRAW);
    }

    @Test
    void measuresTheDurationFromTheJoinToTheEnd() {
        GameFact fact = started.endedWith(Optional.empty(), endedAt);

        assertThat(fact.durationSeconds()).isEqualTo(330);
        assertThat(fact.players()).isEqualTo(List.of("ana", "luis"));
    }
}
