package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Match;

import java.util.List;

public interface MatchSerializer {
    String serialize(Match match);

    String serializeSummaries(List<Match> matches);
}
