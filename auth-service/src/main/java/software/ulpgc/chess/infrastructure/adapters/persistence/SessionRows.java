package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

final class SessionRows {

    private SessionRows() {
    }

    static Session read(ResultSet row) throws SQLException {
        return new Session(
                row.getString("token"),
                Optional.ofNullable(row.getString("account_id")),
                Optional.ofNullable(row.getString("player_id")),
                Role.valueOf(row.getString("role")),
                Optional.ofNullable(row.getObject("expires_at", LocalDateTime.class)).map(SessionRows::instantOf));
    }

    static Object[] valuesOf(Session session) {
        return new Object[]{
                session.token(),
                session.accountId().orElse(null),
                session.playerId().orElse(null),
                session.role().name(),
                session.expiresAt().map(SessionRows::utcTimeOf).orElse(null)};
    }

    private static Instant instantOf(LocalDateTime utcTime) {
        return utcTime.toInstant(ZoneOffset.UTC);
    }

    private static LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
