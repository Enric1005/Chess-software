package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MySqlMatchStore implements MatchStore {
    private static final String createMatches = """
            CREATE TABLE IF NOT EXISTS matches (
                game_id VARCHAR(64) PRIMARY KEY,
                white_id VARCHAR(64) NOT NULL,
                black_id VARCHAR(64) NOT NULL,
                result VARCHAR(16) NOT NULL,
                end_reason VARCHAR(16) NOT NULL,
                ended_at DATETIME(3) NOT NULL,
                INDEX white_index (white_id),
                INDEX black_index (black_id))""";
    private static final String createMoves = """
            CREATE TABLE IF NOT EXISTS match_moves (
                game_id VARCHAR(64) NOT NULL,
                ply INT NOT NULL,
                from_square CHAR(2) NOT NULL,
                to_square CHAR(2) NOT NULL,
                promotion CHAR(1) NULL,
                fen_after VARCHAR(100) NOT NULL,
                PRIMARY KEY (game_id, ply),
                FOREIGN KEY (game_id) REFERENCES matches (game_id) ON DELETE CASCADE)""";
    private static final String insertMatch =
            "INSERT IGNORE INTO matches (game_id, white_id, black_id, result, end_reason, ended_at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String insertMove =
            "INSERT INTO match_moves (game_id, ply, from_square, to_square, promotion, fen_after) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String selectMatch = "SELECT * FROM matches WHERE game_id = ?";
    private static final String selectMoves = "SELECT * FROM match_moves WHERE game_id = ? ORDER BY ply";
    private static final String selectPlayerMatches =
            "SELECT * FROM matches WHERE white_id = ? OR black_id = ? ORDER BY ended_at DESC, game_id";
    private static final String selectPlayerMoves = """
            SELECT * FROM match_moves WHERE game_id IN (SELECT game_id FROM matches WHERE white_id = ? OR black_id = ?)
            ORDER BY game_id, ply""";

    private final MySqlDatabase database;

    public MySqlMatchStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlMatchStore createTablesIfMissing() {
        database.run(connection -> connection.prepareStatement(createMatches).execute());
        database.run(connection -> connection.prepareStatement(createMoves).execute());
        return this;
    }

    @Override
    public boolean add(Match match) {
        return database.run(connection -> addInTransaction(connection, match));
    }

    @Override
    public Optional<Match> find(String gameId) {
        return database.run(connection -> matchFrom(connection, gameId));
    }

    @Override
    public List<Match> findByPlayer(String playerId) {
        return database.run(connection -> matchesOf(connection, playerId));
    }

    private boolean addInTransaction(Connection connection, Match match) throws SQLException {
        connection.setAutoCommit(false);
        boolean added = statement(connection, insertMatch, MatchRows.valuesOf(match)).executeUpdate() > 0;
        if (added) addMoves(connection, match);
        connection.commit();
        return added;
    }

    private void addMoves(Connection connection, Match match) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(insertMove);
        for (MatchMove move : match.moves()) {
            bind(statement, MatchRows.valuesOf(match.gameId(), move));
            statement.addBatch();
        }
        statement.executeBatch();
    }

    private Optional<Match> matchFrom(Connection connection, String gameId) throws SQLException {
        ResultSet rows = statement(connection, selectMatch, gameId).executeQuery();
        if (!rows.next()) return Optional.empty();
        return Optional.of(MatchRows.readMatch(rows, movesIn(statement(connection, selectMoves, gameId).executeQuery())));
    }

    private List<Match> matchesOf(Connection connection, String playerId) throws SQLException {
        Map<String, List<MatchMove>> moves = movesByGame(statement(connection, selectPlayerMoves, playerId, playerId).executeQuery());
        ResultSet rows = statement(connection, selectPlayerMatches, playerId, playerId).executeQuery();
        List<Match> matches = new ArrayList<>();
        while (rows.next()) {
            matches.add(MatchRows.readMatch(rows, moves.getOrDefault(rows.getString("game_id"), List.of())));
        }
        return matches;
    }

    private List<MatchMove> movesIn(ResultSet rows) throws SQLException {
        List<MatchMove> moves = new ArrayList<>();
        while (rows.next()) {
            moves.add(MatchRows.readMove(rows));
        }
        return moves;
    }

    private Map<String, List<MatchMove>> movesByGame(ResultSet rows) throws SQLException {
        Map<String, List<MatchMove>> moves = new HashMap<>();
        while (rows.next()) {
            moves.computeIfAbsent(rows.getString("game_id"), gameId -> new ArrayList<>()).add(MatchRows.readMove(rows));
        }
        return moves;
    }

    private PreparedStatement statement(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        bind(statement, values);
        return statement;
    }

    private void bind(PreparedStatement statement, Object... values) throws SQLException {
        for (int index = 0; index < values.length; index++) {
            statement.setObject(index + 1, values[index]);
        }
    }
}
