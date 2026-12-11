package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.GameFact;

import java.util.Optional;

public interface GameFactStore {
    Optional<GameFact> find(String gameId);

    void save(GameFact fact);
}
