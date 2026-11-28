package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.List;
import java.util.Optional;

public class MySqlGameStore implements GameStore {
    @Override
    public Optional<String> load(String id) {
        return Optional.empty();
    }

    @Override
    public List<String> loadAll() {
        return List.of();
    }

    @Override
    public void save(String id, String game) {

    }
}
