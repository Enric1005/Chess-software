package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;

import java.util.List;
import java.util.Optional;

public interface GameStore {
    Optional<String> load(String id);

    Optional<String> loadByCode(String code);

    List<String> loadAll();

    List<String> loadIn(GameStatus status);

    void save(Game game, String json);
}
