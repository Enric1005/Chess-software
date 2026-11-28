package software.ulpgc.architecture.operations;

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
    private final Operation create = new CreateGameOperation(GameJson.repository(store), () -> "game-1", () -> now, events);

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
}
