package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class ListGamesOperation implements Operation {
    public static final String unknownStatusReason = "Estado de partida desconocido: ";

    private final GameRepository games;
    private final GameSerializer serializer;

    public ListGamesOperation(GameRepository games, GameSerializer serializer) {
        this.games = games;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> status = input.queryParam("status");
        if (status.isEmpty()) return Output.ok(serializer.serializeAll(games.findAll()));
        Optional<GameStatus> filter = statusNamed(status.get());
        if (filter.isEmpty()) return Output.badRequest(unknownStatusReason + status.get());
        return Output.ok(serializer.serializeAll(games.findIn(filter.get())));
    }

    private Optional<GameStatus> statusNamed(String name) {
        for (GameStatus status : GameStatus.values()) {
            if (status.name().equalsIgnoreCase(name)) return Optional.of(status);
        }
        return Optional.empty();
    }
}
