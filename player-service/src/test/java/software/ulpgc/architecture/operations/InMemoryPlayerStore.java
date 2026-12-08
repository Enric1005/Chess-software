package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryPlayerStore implements PlayerStore {
    private final Map<String, Player> players = new LinkedHashMap<>();

    @Override
    public Optional<Player> find(String id) {
        return Optional.ofNullable(players.get(id));
    }

    @Override
    public Optional<Player> findByUsername(String username) {
        for (Player player : players.values()) {
            if (player.username().equalsIgnoreCase(username)) return Optional.of(player);
        }
        return Optional.empty();
    }

    @Override
    public boolean add(Player player) {
        if (players.containsKey(player.id()) || findByUsername(player.username()).isPresent()) return false;
        players.put(player.id(), player);
        return true;
    }

    @Override
    public void update(Player player) {
        players.put(player.id(), player);
    }
}
