package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class Matches {

    private Matches() {
    }

    public static Match matchOf(String gameId, String white, String black, Instant endedAt) {
        return new Match(gameId, white, black, MatchResult.WHITE_WINS, EndReason.RESIGNED, endedAt,
                List.of(new MatchMove(1, "e2", "e4", Optional.empty(), "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1")));
    }
}
