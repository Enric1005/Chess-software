package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.ConcurrentGameUpdateException;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryGameStore implements GameStore {
    private final Map<String, String> jsons = new LinkedHashMap<>();
    private final Map<String, Game> games = new LinkedHashMap<>();

    @Override
    public Optional<String> load(String id) {
        return Optional.ofNullable(jsons.get(id));
    }

    @Override
    public Optional<String> loadByCode(String code) {
        for (Game game : games.values()) {
            if (game.room().code().equals(Optional.of(code))) return Optional.of(jsons.get(game.id()));
        }
        return Optional.empty();
    }

    @Override
    public List<String> loadAll() {
        return new ArrayList<>(jsons.values());
    }

    @Override
    public List<String> loadIn(GameStatus status) {
        List<String> found = new ArrayList<>();
        for (Game game : games.values()) {
            if (game.status() == status) found.add(jsons.get(game.id()));
        }
        return found;
    }

    @Override
    public void save(Game game, String json) {
        if (!isNextVersion(game)) throw new ConcurrentGameUpdateException(game.id(), game.version());
        jsons.put(game.id(), json);
        games.put(game.id(), game);
    }

    private boolean isNextVersion(Game game) {
        if (!games.containsKey(game.id())) return true;
        return games.get(game.id()).version() == game.version() - 1;
    }
}
