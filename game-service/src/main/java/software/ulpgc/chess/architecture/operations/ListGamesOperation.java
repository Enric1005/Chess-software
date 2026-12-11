package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.ArrayList;
import java.util.List;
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
        String viewer = PlayerHeader.playerOf(input).orElse("");
        if (status.isEmpty()) return Output.ok(serializer.serializeAll(visibleTo(viewer, games.findAll())));
        Optional<GameStatus> filter = statusNamed(status.get());
        if (filter.isEmpty()) return Output.badRequest(unknownStatusReason + status.get());
        return Output.ok(serializer.serializeAll(visibleTo(viewer, games.findIn(filter.get()))));
    }

    private List<Game> visibleTo(String viewer, List<Game> found) {
        List<Game> visible = new ArrayList<>();
        for (Game game : found) {
            if (!game.isHiddenFrom(viewer)) visible.add(game);
        }
        return visible;
    }

    private Optional<GameStatus> statusNamed(String name) {
        for (GameStatus status : GameStatus.values()) {
            if (status.name().equalsIgnoreCase(name)) return Optional.of(status);
        }
        return Optional.empty();
    }
}
