package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.GameClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.operations.ListGamesOperation;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ListGamesOperationTest {
    private final GameStore store = new InMemoryGameStore();
    private final GameSerializer serializer = GameJson.serializer();
    private final Operation list = new ListGamesOperation(store, serializer, GameJson.deserializer());
    private final Game waiting = Game.waiting("game-1", "player-1");
    private final Game playing = new Game("game-2", "player-2", Optional.of("player-3"), GameStatus.IN_PROGRESS, Position.initial(), List.of(), GameClock.unlimited(), 1);

    @BeforeEach
    void storeGames() {
        store.save(waiting.id(), serializer.serialize(waiting));
        store.save(playing.id(), serializer.serialize(playing));
    }

    @Test
    void listsEveryGameWithoutFilter() {
        assertThat(list.execute(FakeInput.empty())).isEqualTo(Operation.Output.ok(serializer.serializeAll(List.of(waiting, playing))));
    }

    @Test
    void filtersByStatusToShowTheOpenRooms() {
        assertThat(list.execute(FakeInput.withQueryParam("status", "WAITING")))
                .isEqualTo(Operation.Output.ok(serializer.serializeAll(List.of(waiting))));
        assertThat(list.execute(FakeInput.withQueryParam("status", "in_progress")))
                .isEqualTo(Operation.Output.ok(serializer.serializeAll(List.of(playing))));
    }

    @Test
    void answersAnEmptyListWhenNothingMatches() {
        assertThat(list.execute(FakeInput.withQueryParam("status", "CHECKMATE")).body()).isEqualTo("[]");
    }

    @Test
    void rejectsAnUnknownStatus() {
        assertThat(list.execute(FakeInput.withQueryParam("status", "PAUSED")))
                .isEqualTo(Operation.Output.badRequest(ListGamesOperation.unknownStatusReason + "PAUSED"));
    }
}
