package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.events.PlayerJoined;
import software.ulpgc.chess.architecture.operations.JoinByCodeOperation;
import software.ulpgc.chess.architecture.operations.support.GameEntry;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JoinByCodeOperationTest {
    private static final Instant now = Instant.parse("2026-12-09T12:00:00Z");

    private final GameRepository games = GameJson.repository(new InMemoryGameStore());
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final Operation join = new JoinByCodeOperation(games,
            new GameEntry(games, () -> now, TestGameEvents.recordingInto(events, new RecordingMatchArchive(), () -> now)));
    private final Game privateRoom = Game.waiting("game-1", "white-1", GameClock.unlimited(),
            new Room(Optional.of("Sala de Ana"), Optional.of("K7P2QX")));

    @Test
    void joinsThePrivateRoomWithItsCode() {
        games.save(privateRoom);

        Operation.Output output = join.execute(withCode("black-1", "K7P2QX"));

        Game joined = GameJson.deserializer().deserialize(output.body());
        assertThat(output.status()).isEqualTo(200);
        assertThat(joined.blackPlayerId()).contains("black-1");
        assertThat(joined.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(events.published()).containsExactly(new PlayerJoined("game-1", "black-1", now));
    }

    @Test
    void acceptsTheCodeWrittenInLowercaseAndWithSpaces() {
        games.save(privateRoom);

        assertThat(join.execute(withCode("black-1", " k7p2qx ")).status()).isEqualTo(200);
    }

    @Test
    void answersNotFoundForAnUnknownCode() {
        games.save(privateRoom);

        assertThat(join.execute(withCode("black-1", "ZZZZZZ")))
                .isEqualTo(Operation.Output.notFound(JoinByCodeOperation.unknownCodeReason));
        assertThat(events.published()).isEmpty();
    }

    @Test
    void answersConflictWhenTheRoomIsNoLongerWaiting() {
        games.save(privateRoom.joinedBy("black-1", now));

        assertThat(join.execute(withCode("black-2", "K7P2QX")))
                .isEqualTo(Operation.Output.conflict(GameEntry.notWaitingReason));
    }

    @Test
    void cannotJoinYourOwnRoom() {
        games.save(privateRoom);

        assertThat(join.execute(withCode("white-1", "K7P2QX")))
                .isEqualTo(Operation.Output.badRequest(GameEntry.ownGameReason));
    }

    @Test
    void asksForTheCodeWhenItIsMissing() {
        assertThat(join.execute(withCode("black-1", "  ")))
                .isEqualTo(Operation.Output.badRequest(JoinByCodeOperation.missingCodeReason));
        assertThat(join.execute(new FakeInput("", Map.of(), Map.of(), Map.of(PlayerHeader.name, "black-1"))))
                .isEqualTo(Operation.Output.badRequest(JoinByCodeOperation.missingCodeReason));
    }

    @Test
    void rejectsARequestWithoutPlayer() {
        assertThat(join.execute(FakeInput.withQueryParam("code", "K7P2QX")))
                .isEqualTo(Operation.Output.badRequest(PlayerHeader.missingReason));
    }

    private FakeInput withCode(String player, String code) {
        return new FakeInput("", Map.of(), Map.of("code", code), Map.of(PlayerHeader.name, player));
    }
}
