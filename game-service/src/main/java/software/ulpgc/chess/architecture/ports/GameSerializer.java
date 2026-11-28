package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;

import java.util.List;

public interface GameSerializer {
    String serialize(Game game);

    String serializeAll(List<Game> games);
}
