package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Room;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.PlayerJoined;
import software.ulpgc.chess.architecture.operations.support.GameEntry;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.JoinGameOperation;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JoinGameOperationTest {
    private static final Instant now = Instant.parse("2026-11-28T12:00:00Z");

    private final GameRepository games = GameJson.repository(new InMemoryGameStore());
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final Operation join = new JoinGameOperation(games, new GameEntry(games, () -> now, TestGameEvents.recordingInto(events, new RecordingMatchArchive(), () -> now)));

    @Test
    void secondPlayerJoinsWithBlackAndTheGameStarts() {
        games.save(Game.waiting("game-1", "white-1"));

        Operation.Output output = join.execute(FakeInput.forGame("game-1", "black-1", ""));

        Game joined = GameJson.deserializer().deserialize(output.body());
        assertThat(output.status()).isEqualTo(200);
        assertThat(joined.blackPlayerId()).contains("black-1");
        assertThat(joined.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(joined.version()).isEqualTo(1);
        assertThat(games.find("game-1")).contains(joined);
    }

    @Test
    void publishesPlayerJoined() {
        games.save(Game.waiting("game-1", "white-1"));

        join.execute(FakeInput.forGame("game-1", "black-1", ""));

        assertThat(events.published()).containsExactly(new PlayerJoined("game-1", "black-1", now));
    }

    @Test
    void cannotJoinYourOwnGame() {
        games.save(Game.waiting("game-1", "white-1"));

        assertThat(join.execute(FakeInput.forGame("game-1", "white-1", "")))
                .isEqualTo(Operation.Output.badRequest(GameEntry.ownGameReason));
        assertThat(events.published()).isEmpty();
    }

    @Test
    void cannotJoinAGameThatAlreadyHasTwoPlayers() {
        games.save(Game.waiting("game-1", "white-1").joinedBy("black-1", now));

        assertThat(join.execute(FakeInput.forGame("game-1", "third-1", "")))
                .isEqualTo(Operation.Output.conflict(GameEntry.notWaitingReason));
        assertThat(games.find("game-1").get().blackPlayerId()).isEqualTo(Optional.of("black-1"));
    }

    @Test
    void answersNotFoundAndBadRequestBeforeChangingAnything() {
        assertThat(join.execute(FakeInput.forGame("missing", "black-1", "")))
                .isEqualTo(Operation.Output.notFound(RetrieveGameOperation.notFoundReason));
        assertThat(join.execute(FakeInput.withPathParam("id", "game-1")))
                .isEqualTo(Operation.Output.badRequest(PlayerHeader.missingReason));
        assertThat(events.published()).isEmpty();
    }

    @Test
    void aPrivateRoomCannotBeJoinedByItsId() {
        games.save(Game.waiting("game-1", "white-1", GameClock.unlimited(), new Room(Optional.empty(), Optional.of("K7P2QX"))));

        assertThat(join.execute(FakeInput.forGame("game-1", "black-1", "")))
                .isEqualTo(Operation.Output.forbidden(JoinGameOperation.privateRoomReason));
        assertThat(events.published()).isEmpty();
    }
}
