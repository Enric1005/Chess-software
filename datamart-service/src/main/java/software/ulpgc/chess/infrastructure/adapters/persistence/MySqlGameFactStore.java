package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.model.GameResult;
import software.ulpgc.chess.architecture.ports.GameFactStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public class MySqlGameFactStore implements GameFactStore {
    private static final String createGameFacts = """
            CREATE TABLE IF NOT EXISTS game_facts (
                game_id VARCHAR(64) PRIMARY KEY,
                white_id VARCHAR(64) NOT NULL,
                black_id VARCHAR(64) NULL,
                started_at DATETIME(3) NULL,
                ended_at DATETIME(3) NULL,
                result VARCHAR(16) NULL,
                opening VARCHAR(64) NOT NULL)""";
    private static final String selectFact = "SELECT * FROM game_facts WHERE game_id = ?";
    private static final String replaceFact =
            "REPLACE INTO game_facts (game_id, white_id, black_id, started_at, ended_at, result, opening) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private final MySqlDatabase database;

    public MySqlGameFactStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlGameFactStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createGameFacts).execute());
        return this;
    }

    @Override
    public Optional<GameFact> find(String gameId) {
        return database.run(connection -> factIn(connection, gameId));
    }

    @Override
    public void save(GameFact fact) {
        database.run(connection -> replace(connection, fact));
    }

    private Optional<GameFact> factIn(Connection connection, String gameId) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(selectFact);
        statement.setString(1, gameId);
        ResultSet rows = statement.executeQuery();
        if (!rows.next()) return Optional.empty();
        return Optional.of(factOf(rows));
    }

    private GameFact factOf(ResultSet row) throws SQLException {
        return new GameFact(
                row.getString("game_id"),
                row.getString("white_id"),
                Optional.ofNullable(row.getString("black_id")),
                instantOf(row, "started_at"),
                instantOf(row, "ended_at"),
                Optional.ofNullable(row.getString("result")).map(GameResult::valueOf),
                movesOf(row.getString("opening")));
    }

    private int replace(Connection connection, GameFact fact) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(replaceFact);
        statement.setString(1, fact.gameId());
        statement.setString(2, fact.whiteId());
        statement.setString(3, fact.blackId().orElse(null));
        statement.setObject(4, fact.startedAt().map(this::utcTimeOf).orElse(null));
        statement.setObject(5, fact.endedAt().map(this::utcTimeOf).orElse(null));
        statement.setString(6, fact.result().map(GameResult::name).orElse(null));
        statement.setString(7, fact.opening());
        return statement.executeUpdate();
    }

    private Optional<Instant> instantOf(ResultSet row, String column) throws SQLException {
        return Optional.ofNullable(row.getObject(column, LocalDateTime.class)).map(time -> time.toInstant(ZoneOffset.UTC));
    }

    private LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private List<String> movesOf(String opening) {
        if (opening.isEmpty()) return List.of();
        return List.of(opening.split(" "));
    }
}
