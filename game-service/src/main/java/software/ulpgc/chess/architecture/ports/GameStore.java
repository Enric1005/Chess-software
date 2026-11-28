package software.ulpgc.chess.architecture.ports;

import java.util.List;
import java.util.Optional;

public interface GameStore {
    Optional<String> load(String id);

    List<String> loadAll();

    void save(String id, String game);
}
