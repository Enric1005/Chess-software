package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.SessionStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class MySqlSessionStore implements SessionStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS sessions (
                token VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                account_id VARCHAR(64) NULL,
                player_id VARCHAR(64) NULL,
                role VARCHAR(16) NOT NULL,
                expires_at DATETIME NULL)""";
    private static final String select = "SELECT * FROM sessions WHERE token = ?";
    private static final String insert = "INSERT INTO sessions (token, account_id, player_id, role, expires_at) VALUES (?, ?, ?, ?, ?)";

    private static final String delete = "DELETE FROM sessions WHERE token = ?";

    private final MySqlDatabase database;

    public MySqlSessionStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlSessionStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createTable).execute());
        return this;
    }

    @Override
    public Optional<Session> find(String token) {
        return database.run(connection -> sessionFrom(connection, token));
    }

    @Override
    public void add(Session session) {
        database.run(connection -> statement(connection, insert, SessionRows.valuesOf(session)).executeUpdate());
    }

    @Override
    public void remove(String token) {
        database.run(connection -> statement(connection, delete, token).executeUpdate());
    }

    private Optional<Session> sessionFrom(Connection connection, String token) throws SQLException {
        ResultSet rows = statement(connection, select, token).executeQuery();
        if (!rows.next()) return Optional.empty();
        return Optional.of(SessionRows.read(rows));
    }

    private PreparedStatement statement(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < values.length; index++) {
            statement.setObject(index + 1, values[index]);
        }
        return statement;
    }
}
