package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Player;

import java.util.Optional;

public interface PlayerStore {
    Optional<Player> find(String id);

    Optional<Player> findByUsername(String username);

    boolean add(Player player);

    void update(Player player);
}
