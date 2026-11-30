package software.ulpgc.architecture.operations.support;

import software.ulpgc.architecture.operations.RecordingEventPublisher;
import software.ulpgc.architecture.operations.RecordingMatchArchive;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.model.events.MoveMade;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class GameEventsTest {
    private static final Instant now = Instant.parse("2026-11-28T12:00:00Z");

    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final RecordingMatchArchive archive = new RecordingMatchArchive();
    private final GameEvents gameEvents = new GameEvents(events, archive, () -> now, new FenPositionSerializer());
    private final Move kingPawn = new Move(Square.of("e2"), Square.of("e4"));
    private final Game started = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

    @Test
    void aMoveThatKeepsTheGameGoingPublishesOnlyMoveMade() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.IN_PROGRESS, now), "white-1", kingPawn);

        assertThat(events.published()).hasSize(1).first().isInstanceOf(MoveMade.class);
    }

    @Test
    void aMoveThatEndsTheGameAlsoPublishesGameEnded() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.CHECKMATE, now), "white-1", kingPawn);

        assertThat(events.published()).hasSize(2);
        assertThat(events.published().getLast()).isEqualTo(new GameEnded("game-1", "CHECKMATE", "white-1", now));
    }

    @Test
    void drawsHaveNoWinner() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.STALEMATE, now), "white-1", kingPawn);

        assertThat(events.published().getLast()).isEqualTo(new GameEnded("game-1", "STALEMATE", null, now));
    }

    @Test
    void archivesOnlyWhenTheGameEnds() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.IN_PROGRESS, now), "white-1", kingPawn);
        assertThat(archive.archived()).isEmpty();

        Game finished = started.after(kingPawn, GameStatus.CHECKMATE, now);
        gameEvents.moveMade(finished, "white-1", kingPawn);

        assertThat(archive.archived()).containsExactly(finished);
    }
}
