package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;

import java.util.Optional;

public interface MatchArchive {
    void archive(Game game, Optional<String> winnerPlayerId);
}
