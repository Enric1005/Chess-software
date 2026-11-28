package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryGameStore implements GameStore {
    private final Map<String, String> games = new LinkedHashMap<>();

    @Override
    public Optional<String> load(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public List<String> loadAll() {
        return new ArrayList<>(games.values());
    }

    @Override
    public void save(String id, String game) {
        games.put(id, game);
    }
}
