package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.operations.AbandonOperation;
import software.ulpgc.chess.architecture.operations.JoinGameOperation;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AbandonOperationTest {
    private static final Instant now = Instant.parse("2026-11-28T13:00:00Z");

    private final GameRepository games = GameJson.repository(new InMemoryGameStore());
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final RecordingMatchArchive archive = new RecordingMatchArchive();
    private final Operation abandon = new AbandonOperation(games, new GameEvents(events, archive, () -> now, new FenPositionSerializer()));

    @Test
    void abandoningAWaitingRoomClosesItWithoutWinner() {
        games.save(Game.waiting("game-1", "white-1"));

        Operation.Output output = abandon.execute(FakeInput.forGame("game-1", "white-1", ""));

        assertThat(output.status()).isEqualTo(200);
        assertThat(games.find("game-1").get().status()).isEqualTo(GameStatus.ABANDONED);
        assertThat(events.published()).containsExactly(new GameEnded("game-1", "ABANDONED", null, now));
        assertThat(archive.archived()).hasSize(1);
    }

    @Test
    void nobodyCanJoinAClosedRoom() {
        games.save(Game.waiting("game-1", "white-1"));
        abandon.execute(FakeInput.forGame("game-1", "white-1", ""));

        assertThat(new JoinGameOperation(games, () -> now, events).execute(FakeInput.forGame("game-1", "black-1", "")))
                .isEqualTo(Operation.Output.conflict(JoinGameOperation.notWaitingReason));
    }

    @Test
    void aGameInProgressIsLeftByResigningNotByAbandoning() {
        games.save(Game.waiting("game-1", "white-1").joinedBy("black-1", now));

        assertThat(abandon.execute(FakeInput.forGame("game-1", "white-1", "")))
                .isEqualTo(Operation.Output.conflict(AbandonOperation.inProgressReason));
        assertThat(games.find("game-1").get().status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(events.published()).isEmpty();
    }

    @Test
    void onlyTheCreatorCanCloseTheRoomAndOnlyOnce() {
        games.save(Game.waiting("game-1", "white-1"));
        games.save(Game.waiting("game-2", "white-2").joinedBy("black-2", now).endedAs(GameStatus.CHECKMATE));

        assertThat(abandon.execute(FakeInput.forGame("game-1", "stranger", "")))
                .isEqualTo(Operation.Output.forbidden(AbandonOperation.notCreatorReason));
        assertThat(abandon.execute(FakeInput.forGame("game-2", "white-2", "")))
                .isEqualTo(Operation.Output.conflict(AbandonOperation.alreadyFinishedReason));
        abandon.execute(FakeInput.forGame("game-1", "white-1", ""));
        abandon.execute(FakeInput.forGame("game-1", "white-1", ""));

        assertThat(archive.archived()).hasSize(1);
    }
}
