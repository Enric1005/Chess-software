package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.RecordingGameListener;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.model.events.MoveMade;
import software.ulpgc.chess.architecture.model.events.PlayerJoined;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GameEventsTest {
    private static final Instant now = Instant.parse("2026-12-02T12:00:00Z");

    private final RecordingGameListener first = new RecordingGameListener();
    private final RecordingGameListener second = new RecordingGameListener();
    private final GameEvents gameEvents = new GameEvents(List.of(first, second), () -> now, new FenPositionSerializer());
    private final Move kingPawn = new Move(Square.of("e2"), Square.of("e4"));
    private final Game waiting = Game.waiting("game-1", "white-1");
    private final Game started = waiting.joinedBy("black-1", now);

    @Test
    void everyListenerReceivesEveryEventInOrder() {
        gameEvents.gameCreated(waiting);
        gameEvents.playerJoined(started, "black-1");

        List<Object> expected = List.of(new GameCreated("game-1", "white-1", now), new PlayerJoined("game-1", "black-1", now));
        assertThat(first.events()).isEqualTo(expected);
        assertThat(second.events()).isEqualTo(expected);
    }

    @Test
    void listenersReceiveTheGameTheEventIsAbout() {
        gameEvents.playerJoined(started, "black-1");

        assertThat(first.games()).containsExactly(started);
    }

    @Test
    void aMoveThatKeepsTheGameGoingNotifiesOnlyMoveMade() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.IN_PROGRESS, now), "white-1", kingPawn);

        assertThat(first.events()).hasSize(1).first().isInstanceOf(MoveMade.class);
    }

    @Test
    void aMoveThatEndsTheGameAlsoNotifiesGameEnded() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.CHECKMATE, now), "white-1", kingPawn);

        assertThat(first.events()).hasSize(2);
        assertThat(first.events().getLast()).isEqualTo(new GameEnded("game-1", "CHECKMATE", "white-1", now));
    }

    @Test
    void drawsHaveNoWinner() {
        gameEvents.moveMade(started.after(kingPawn, GameStatus.STALEMATE, now), "white-1", kingPawn);

        assertThat(first.events().getLast()).isEqualTo(new GameEnded("game-1", "STALEMATE", null, now));
    }
}
