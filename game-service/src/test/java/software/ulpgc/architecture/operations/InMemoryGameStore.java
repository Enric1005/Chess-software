package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.HashMap;
import java.util.Map;

public class InMemoryGameStore implements GameStore {
    private final Map<String, String> games = new HashMap<>();

    @Override
    public String load(String id) {
        return games.get(id);
    }

    @Override
    public void save(String id, String game) {
        games.put(id, game);
    }
}
