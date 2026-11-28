package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;

public interface MatchArchive {
    void archive(Game game);
}
