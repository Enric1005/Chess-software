package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Player;

public interface PlayerSerializer {
    String serialize(Player player);
}
