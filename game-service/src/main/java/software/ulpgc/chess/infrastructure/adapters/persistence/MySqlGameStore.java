package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.ConcurrentGameUpdateException;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MySqlGameStore implements GameStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS games (
                id VARCHAR(64) PRIMARY KEY,
                white_player_id VARCHAR(64) NOT NULL,
                black_player_id VARCHAR(64) NULL,
                status VARCHAR(16) NOT NULL,
                name VARCHAR(30) NULL,
                code CHAR(6) NULL,
                data MEDIUMTEXT NOT NULL,
                version INT NOT NULL,
                updated_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
                INDEX games_by_status (status),
                UNIQUE INDEX games_by_code (code))""";
    private static final String countRoomColumns = """
            SELECT COUNT(*) FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'games' AND column_name = 'code'""";
    private static final String addRoomColumns = """
            ALTER TABLE games ADD COLUMN name VARCHAR(30) NULL AFTER status, ADD COLUMN code CHAR(6) NULL AFTER name,
                ADD UNIQUE INDEX games_by_code (code)""";
    private static final String selectOne = "SELECT data FROM games WHERE id = ?";
    private static final String selectByCode = "SELECT data FROM games WHERE code = ?";
    private static final String selectAll = "SELECT data FROM games ORDER BY updated_at DESC";
    private static final String selectInStatus = "SELECT data FROM games WHERE status = ? ORDER BY updated_at DESC";
    private static final String insert = """
            INSERT IGNORE INTO games (white_player_id, black_player_id, status, name, code, data, version, id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String update = """
            UPDATE games SET white_player_id = ?, black_player_id = ?, status = ?, name = ?, code = ?, data = ?,
                version = version + 1
            WHERE version + 1 = ? AND id = ?""";
    private static final int firstVersion = 0;

    private final MySqlDatabase database;

    public MySqlGameStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlGameStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createTable).execute());
        database.run(this::addRoomColumnsIfMissing);
        return this;
    }

    private boolean addRoomColumnsIfMissing(Connection connection) throws SQLException {
        ResultSet count = connection.prepareStatement(countRoomColumns).executeQuery();
        count.next();
        if (count.getInt(1) > 0) return false;
        return connection.prepareStatement(addRoomColumns).execute();
    }

    @Override
    public Optional<String> load(String id) {
        List<String> games = database.run(connection -> GameRows.dataOf(statement(connection, selectOne, id)));
        if (games.isEmpty()) return Optional.empty();
        return Optional.of(games.getFirst());
    }

    @Override
    public Optional<String> loadByCode(String code) {
        List<String> games = database.run(connection -> GameRows.dataOf(statement(connection, selectByCode, code)));
        if (games.isEmpty()) return Optional.empty();
        return Optional.of(games.getFirst());
    }

    @Override
    public List<String> loadAll() {
        return database.run(connection -> GameRows.dataOf(connection.prepareStatement(selectAll)));
    }

    @Override
    public List<String> loadIn(GameStatus status) {
        return database.run(connection -> GameRows.dataOf(statement(connection, selectInStatus, status.name())));
    }

    @Override
    public void save(Game game, String json) {
        int changedRows = database.run(connection -> write(connection, game, json));
        if (changedRows == 0) throw new ConcurrentGameUpdateException(game.id(), game.version());
    }

    private int write(Connection connection, Game game, String json) throws SQLException {
        String sql = game.version() == firstVersion ? insert : update;
        return statement(connection, sql, GameRows.valuesOf(game, json)).executeUpdate();
    }

    private PreparedStatement statement(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < values.length; index++) {
            statement.setObject(index + 1, values[index]);
        }
        return statement;
    }
}
