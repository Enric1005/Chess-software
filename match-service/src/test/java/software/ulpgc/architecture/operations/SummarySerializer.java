package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchSerializer;

import java.util.ArrayList;
import java.util.List;

public class SummarySerializer implements MatchSerializer {

    @Override
    public String serialize(Match match) {
        return match.gameId() + " with " + match.moves().size() + " moves";
    }

    @Override
    public String serializeSummaries(List<Match> matches) {
        List<String> gameIds = new ArrayList<>();
        for (Match match : matches) {
            gameIds.add(match.gameId());
        }
        return String.join(",", gameIds);
    }
}
