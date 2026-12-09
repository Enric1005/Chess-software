package software.ulpgc.chess.architecture.model;

import java.time.Instant;
import java.util.List;

public record Match(String gameId, String whitePlayerId, String blackPlayerId, MatchResult result,
                    EndReason endReason, Instant endedAt, List<MatchMove> moves) {

    public Match {
        moves = List.copyOf(moves);
    }
}
