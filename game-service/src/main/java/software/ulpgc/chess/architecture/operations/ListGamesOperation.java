package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ListGamesOperation implements Operation {
    public static final String unknownStatusReason = "Estado de partida desconocido: ";

    private final GameStore store;
    private final GameSerializer serializer;
    private final GameDeserializer deserializer;

    public ListGamesOperation(GameStore store, GameSerializer serializer, GameDeserializer deserializer) {
        this.store = store;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> status = input.queryParam("status");
        if (status.isEmpty()) return Output.ok(serializer.serializeAll(allGames()));
        Optional<GameStatus> filter = statusNamed(status.get());
        if (filter.isEmpty()) return Output.badRequest(unknownStatusReason + status.get());
        return Output.ok(serializer.serializeAll(gamesIn(filter.get())));
    }

    private List<Game> allGames() {
        List<Game> games = new ArrayList<>();
        for (String json : store.loadAll()) {
            games.add(deserializer.deserialize(json));
        }
        return games;
    }

    private List<Game> gamesIn(GameStatus status) {
        List<Game> games = new ArrayList<>();
        for (Game game : allGames()) {
            if (game.status() == status) games.add(game);
        }
        return games;
    }

    private Optional<GameStatus> statusNamed(String name) {
        for (GameStatus status : GameStatus.values()) {
            if (status.name().equalsIgnoreCase(name)) return Optional.of(status);
        }
        return Optional.empty();
    }
}
