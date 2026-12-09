package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Match;

import java.util.List;
import java.util.Optional;

public interface MatchStore {
    boolean add(Match match);

    Optional<Match> find(String gameId);

    List<Match> findByPlayer(String playerId);
}
