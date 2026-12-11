package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import java.util.Map;
import software.ulpgc.chess.architecture.model.GameClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Room;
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
    private final Operation list = new ListGamesOperation(GameJson.repository(store), serializer);
    private final Game waiting = Game.waiting("game-1", "player-1");
    private final Game playing = new Game("game-2", "player-2", Optional.of("player-3"), GameStatus.IN_PROGRESS, Position.initial(), List.of(), GameClock.unlimited(), Room.unnamedPublic(), 0);

    @BeforeEach
    void storeGames() {
        store.save(waiting, serializer.serialize(waiting));
        store.save(playing, serializer.serialize(playing));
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

    @Test
    void hidesPrivateRoomsFromEveryoneButTheirCreator() {
        Game privateRoom = Game.waiting("game-3", "player-4", GameClock.unlimited(), new Room(Optional.empty(), Optional.of("K7P2QX")));
        GameJson.repository(store).save(privateRoom);

        assertThat(list.execute(new FakeInput("", Map.of(), Map.of("status", "WAITING"), Map.of(PlayerHeader.name, "player-5"))))
                .isEqualTo(Operation.Output.ok(serializer.serializeAll(List.of(waiting))));
        assertThat(list.execute(new FakeInput("", Map.of(), Map.of("status", "WAITING"), Map.of(PlayerHeader.name, "player-4"))))
                .isEqualTo(Operation.Output.ok(serializer.serializeAll(List.of(waiting, privateRoom))));
        assertThat(list.execute(FakeInput.empty()))
                .isEqualTo(Operation.Output.ok(serializer.serializeAll(List.of(waiting, playing))));
    }
}
