package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class MySqlPlayerStore implements PlayerStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS players (
                player_id VARCHAR(64) PRIMARY KEY,
                username VARCHAR(20) NOT NULL UNIQUE,
                account_id VARCHAR(64) NULL,
                guest BOOLEAN NOT NULL)""";
    private static final String selectById = "SELECT player_id, username, account_id, guest FROM players WHERE player_id = ?";
    private static final String selectByUsername = "SELECT player_id, username, account_id, guest FROM players WHERE username = ?";
    private static final String insert = "INSERT IGNORE INTO players (username, account_id, guest, player_id) VALUES (?, ?, ?, ?)";
    private static final String update = "UPDATE players SET username = ?, account_id = ?, guest = ? WHERE player_id = ?";

    private final MySqlDatabase database;

    public MySqlPlayerStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlPlayerStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createTable).execute());
        return this;
    }

    @Override
    public Optional<Player> find(String id) {
        return database.run(connection -> playerFrom(connection, selectById, id));
    }

    @Override
    public Optional<Player> findByUsername(String username) {
        return database.run(connection -> playerFrom(connection, selectByUsername, username));
    }

    @Override
    public boolean add(Player player) {
        return database.run(connection -> statement(connection, insert, valuesOf(player)).executeUpdate()) > 0;
    }

    @Override
    public void update(Player player) {
        database.run(connection -> statement(connection, update, valuesOf(player)).executeUpdate());
    }

    private Optional<Player> playerFrom(Connection connection, String sql, String value) throws SQLException {
        ResultSet rows = statement(connection, sql, value).executeQuery();
        if (!rows.next()) return Optional.empty();
        return Optional.of(playerIn(rows));
    }

    private Player playerIn(ResultSet row) throws SQLException {
        return new Player(
                row.getString("player_id"),
                row.getString("username"),
                Optional.ofNullable(row.getString("account_id")),
                row.getBoolean("guest"));
    }

    private Object[] valuesOf(Player player) {
        return new Object[]{player.username(), player.accountId().orElse(null), player.guest(), player.id()};
    }

    private PreparedStatement statement(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < values.length; index++) {
            statement.setObject(index + 1, values[index]);
        }
        return statement;
    }
}
