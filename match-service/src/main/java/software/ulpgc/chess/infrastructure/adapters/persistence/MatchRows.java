package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

final class MatchRows {

    private MatchRows() {
    }

    static Match readMatch(ResultSet row, List<MatchMove> moves) throws SQLException {
        return new Match(
                row.getString("game_id"),
                row.getString("white_id"),
                row.getString("black_id"),
                MatchResult.valueOf(row.getString("result")),
                EndReason.valueOf(row.getString("end_reason")),
                row.getObject("ended_at", LocalDateTime.class).toInstant(ZoneOffset.UTC),
                moves);
    }

    static MatchMove readMove(ResultSet row) throws SQLException {
        return new MatchMove(
                row.getInt("ply"),
                row.getString("from_square"),
                row.getString("to_square"),
                Optional.ofNullable(row.getString("promotion")),
                row.getString("fen_after"));
    }

    static Object[] valuesOf(Match match) {
        return new Object[]{
                match.gameId(),
                match.whitePlayerId(),
                match.blackPlayerId(),
                match.result().name(),
                match.endReason().name(),
                utcTimeOf(match.endedAt())};
    }

    static Object[] valuesOf(String gameId, MatchMove move) {
        return new Object[]{gameId, move.ply(), move.from(), move.to(), move.promotion().orElse(null), move.fenAfter()};
    }

    private static LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
