package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.RecordingMatchArchive;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.model.events.PlayerJoined;
import software.ulpgc.chess.infrastructure.adapters.MatchArchiveListener;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class MatchArchiveListenerTest {
    private static final Instant now = Instant.parse("2026-12-02T12:00:00Z");

    private final RecordingMatchArchive archive = new RecordingMatchArchive();
    private final MatchArchiveListener listener = new MatchArchiveListener(archive);
    private final Game started = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

    @Test
    void archivesTheGameWhenItEnds() {
        Game resigned = started.endedAs(GameStatus.RESIGNED);

        listener.onEvent(resigned, new GameEnded("game-1", "RESIGNED", "black-1", now));

        assertThat(archive.archived()).containsExactly(resigned);
    }

    @Test
    void ignoresEventsOfGamesThatGoOn() {
        listener.onEvent(started, new PlayerJoined("game-1", "black-1", now));

        assertThat(archive.archived()).isEmpty();
    }
}
