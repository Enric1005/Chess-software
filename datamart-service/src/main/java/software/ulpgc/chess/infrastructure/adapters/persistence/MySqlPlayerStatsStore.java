package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.ports.PlayerStatsStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySqlPlayerStatsStore implements PlayerStatsStore {
    private static final String createPlayerStats = """
            CREATE TABLE IF NOT EXISTS player_stats (
                player_id VARCHAR(64) PRIMARY KEY,
                played INT NOT NULL,
                wins INT NOT NULL,
                draws INT NOT NULL,
                losses INT NOT NULL,
                total_duration_seconds BIGINT NOT NULL)""";
    private static final String selectStats = "SELECT * FROM player_stats WHERE player_id = ?";
    private static final String replaceStats =
            "REPLACE INTO player_stats (player_id, played, wins, draws, losses, total_duration_seconds) VALUES (?, ?, ?, ?, ?, ?)";

    private final MySqlDatabase database;

    public MySqlPlayerStatsStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlPlayerStatsStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createPlayerStats).execute());
        return this;
    }

    @Override
    public PlayerStats playerStatsOf(String playerId) {
        return database.run(connection -> statsIn(connection, playerId));
    }

    @Override
    public void save(PlayerStats stats) {
        database.run(connection -> replace(connection, stats));
    }

    private PlayerStats statsIn(Connection connection, String playerId) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(selectStats);
        statement.setString(1, playerId);
        ResultSet rows = statement.executeQuery();
        if (!rows.next()) return PlayerStats.empty(playerId);
        return new PlayerStats(playerId, rows.getInt("played"), rows.getInt("wins"), rows.getInt("draws"),
                rows.getInt("losses"), rows.getLong("total_duration_seconds"));
    }

    private int replace(Connection connection, PlayerStats stats) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(replaceStats);
        statement.setString(1, stats.playerId());
        statement.setInt(2, stats.played());
        statement.setInt(3, stats.wins());
        statement.setInt(4, stats.draws());
        statement.setInt(5, stats.losses());
        statement.setLong(6, stats.totalDurationSeconds());
        return statement.executeUpdate();
    }
}
