package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.ports.OpeningStatsStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlOpeningStatsStore implements OpeningStatsStore {
    private static final String createOpeningStats = """
            CREATE TABLE IF NOT EXISTS opening_stats (
                opening VARCHAR(64) PRIMARY KEY,
                played INT NOT NULL,
                white_wins INT NOT NULL,
                draws INT NOT NULL,
                black_wins INT NOT NULL)""";
    private static final String selectStats = "SELECT * FROM opening_stats WHERE opening = ?";
    private static final String replaceStats =
            "REPLACE INTO opening_stats (opening, played, white_wins, draws, black_wins) VALUES (?, ?, ?, ?, ?)";

    private static final String selectMostPlayed = "SELECT * FROM opening_stats ORDER BY played DESC, opening LIMIT ?";

    private final MySqlDatabase database;

    public MySqlOpeningStatsStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlOpeningStatsStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createOpeningStats).execute());
        return this;
    }

    @Override
    public OpeningStats openingStatsOf(String opening) {
        return database.run(connection -> statsIn(connection, opening));
    }

    @Override
    public void save(OpeningStats stats) {
        database.run(connection -> replace(connection, stats));
    }

    @Override
    public List<OpeningStats> mostPlayed(int limit) {
        return database.run(connection -> mostPlayedIn(connection, limit));
    }

    private List<OpeningStats> mostPlayedIn(Connection connection, int limit) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(selectMostPlayed);
        statement.setInt(1, limit);
        ResultSet rows = statement.executeQuery();
        List<OpeningStats> openings = new ArrayList<>();
        while (rows.next()) {
            openings.add(statsOf(rows, rows.getString("opening")));
        }
        return openings;
    }

    private OpeningStats statsIn(Connection connection, String opening) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(selectStats);
        statement.setString(1, opening);
        ResultSet rows = statement.executeQuery();
        if (!rows.next()) return OpeningStats.empty(opening);
        return statsOf(rows, opening);
    }

    private OpeningStats statsOf(ResultSet row, String opening) throws SQLException {
        return new OpeningStats(opening, row.getInt("played"), row.getInt("white_wins"), row.getInt("draws"), row.getInt("black_wins"));
    }

    private int replace(Connection connection, OpeningStats stats) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(replaceStats);
        statement.setString(1, stats.opening());
        statement.setInt(2, stats.played());
        statement.setInt(3, stats.whiteWins());
        statement.setInt(4, stats.draws());
        statement.setInt(5, stats.blackWins());
        return statement.executeUpdate();
    }
}
