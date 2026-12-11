package software.ulpgc.architecture.operations;

import java.util.Iterator;
import java.util.Optional;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Room;
import java.util.Map;
import java.util.List;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.architecture.operations.CreateGameOperation;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CreateGameOperationTest {
    private static final Instant now = Instant.parse("2026-11-27T18:00:00Z");

    private final GameStore store = new InMemoryGameStore();
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final Iterator<String> codes = List.of("AAAAAA", "BBBBBB").iterator();
    private final Operation create = new CreateGameOperation(GameJson.repository(store), () -> "game-1", codes::next, TestGameEvents.recordingInto(events, new RecordingMatchArchive(), () -> now));

    @Test
    void createsAWaitingGameWithTheCallerAsWhite() {
        Operation.Output output = create.execute(FakeInput.withHeader(PlayerHeader.name, "player-1"));

        assertThat(output.status()).isEqualTo(201);
        assertThat(GameJson.deserializer().deserialize(output.body())).isEqualTo(Game.waiting("game-1", "player-1"));
    }

    @Test
    void savesTheGameUnderItsId() {
        create.execute(FakeInput.withHeader(PlayerHeader.name, "player-1"));

        assertThat(store.load("game-1")).isPresent();
        assertThat(GameJson.deserializer().deserialize(store.load("game-1").get())).isEqualTo(Game.waiting("game-1", "player-1"));
    }

    @Test
    void publishesGameCreated() {
        create.execute(FakeInput.withHeader(PlayerHeader.name, "player-1"));

        assertThat(events.published()).containsExactly(new GameCreated("game-1", "player-1", now));
    }

    @Test
    void rejectsARequestWithoutPlayerAndPublishesNothing() {
        Operation.Output withoutHeader = create.execute(FakeInput.empty());
        Operation.Output blankHeader = create.execute(FakeInput.withHeader(PlayerHeader.name, "  "));

        assertThat(withoutHeader).isEqualTo(Operation.Output.badRequest(PlayerHeader.missingReason));
        assertThat(blankHeader.status()).isEqualTo(400);
        assertThat(store.loadAll()).isEmpty();
        assertThat(events.published()).isEmpty();
    }

    @Test
    void usesTenMinutesUnlessTheCreatorChoosesAnotherTime() {
        Game byDefault = created(FakeInput.withHeader(PlayerHeader.name, "player-1"));
        Game fiveMinutes = created(new FakeInput("", Map.of(), Map.of("minutes", "5"), Map.of(PlayerHeader.name, "player-1")));
        Game unlimited = created(new FakeInput("", Map.of(), Map.of("minutes", "unlimited"), Map.of(PlayerHeader.name, "player-1")));

        assertThat(byDefault.clock().limit()).contains(Duration.ofMinutes(10));
        assertThat(fiveMinutes.clock().limit()).contains(Duration.ofMinutes(5));
        assertThat(unlimited.clock().isLimited()).isFalse();
    }

    @Test
    void rejectsTimesOutsideTheOffer() {
        for (String minutes : List.of("7", "0", "-5", "abc", "")) {
            Operation.Output output = create.execute(new FakeInput("", Map.of(), Map.of("minutes", minutes), Map.of(PlayerHeader.name, "player-1")));

            assertThat(output).as(minutes).isEqualTo(Operation.Output.badRequest(CreateGameOperation.invalidTimeReason));
        }
        assertThat(events.published()).isEmpty();
    }

    private Game created(FakeInput input) {
        Operation fresh = new CreateGameOperation(GameJson.repository(new InMemoryGameStore()), () -> "game-1", () -> "AAAAAA", TestGameEvents.recordingInto(events, new RecordingMatchArchive(), () -> now));
        return GameJson.deserializer().deserialize(fresh.execute(input).body());
    }

    @Test
    void createsARoomWithItsNameWithoutSurroundingSpaces() {
        Operation.Output output = create.execute(withParams(Map.of("name", "  Sala de Ana  ")));

        Game game = GameJson.deserializer().deserialize(output.body());
        assertThat(output.status()).isEqualTo(201);
        assertThat(game.room()).isEqualTo(new Room(Optional.of("Sala de Ana"), Optional.empty()));
    }

    @Test
    void treatsABlankNameAsNoName() {
        Operation.Output output = create.execute(withParams(Map.of("name", "   ")));

        assertThat(GameJson.deserializer().deserialize(output.body()).room()).isEqualTo(Room.unnamedPublic());
    }

    @Test
    void rejectsANameLongerThanThirtyCharacters() {
        Operation.Output output = create.execute(withParams(Map.of("name", "x".repeat(31))));

        assertThat(output).isEqualTo(Operation.Output.badRequest(CreateGameOperation.longNameReason));
        assertThat(store.load("game-1")).isEmpty();
        assertThat(events.published()).isEmpty();
    }

    @Test
    void acceptsANameOfThirtyCharacters() {
        assertThat(create.execute(withParams(Map.of("name", "ñ".repeat(30)))).status()).isEqualTo(201);
    }

    @Test
    void givesAPrivateRoomACode() {
        Operation.Output output = create.execute(withParams(Map.of("private", "true")));

        assertThat(GameJson.deserializer().deserialize(output.body()).room().code()).contains("AAAAAA");
    }

    @Test
    void picksAnotherCodeWhenTheGeneratedOneIsTaken() {
        GameRepository games = GameJson.repository(store);
        games.save(Game.waiting("game-0", "player-0", GameClock.unlimited(), new Room(Optional.empty(), Optional.of("AAAAAA"))));

        Operation.Output output = create.execute(withParams(Map.of("private", "true")));

        assertThat(GameJson.deserializer().deserialize(output.body()).room().code()).contains("BBBBBB");
    }

    @Test
    void rejectsAnUnknownVisibility() {
        assertThat(create.execute(withParams(Map.of("private", "maybe"))))
                .isEqualTo(Operation.Output.badRequest(CreateGameOperation.invalidVisibilityReason));
    }

    private FakeInput withParams(Map<String, String> params) {
        return new FakeInput("", Map.of(), params, Map.of(PlayerHeader.name, "player-1"));
    }
}
