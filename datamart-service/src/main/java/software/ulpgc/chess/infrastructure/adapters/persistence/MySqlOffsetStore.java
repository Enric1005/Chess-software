package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.ports.OffsetStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySqlOffsetStore implements OffsetStore {
    private static final String createOffsets = """
            CREATE TABLE IF NOT EXISTS offsets (
                file VARCHAR(255) PRIMARY KEY,
                last_line INT NOT NULL)""";
    private static final String selectLastLine = "SELECT last_line FROM offsets WHERE file = ?";
    private static final String upsertLastLine =
            "INSERT INTO offsets (file, last_line) VALUES (?, ?) AS saved ON DUPLICATE KEY UPDATE last_line = saved.last_line";

    private final MySqlDatabase database;

    public MySqlOffsetStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlOffsetStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createOffsets).execute());
        return this;
    }

    @Override
    public int lastLine(String file) {
        return database.run(connection -> lastLineIn(connection, file));
    }

    @Override
    public void save(String file, int lastLine) {
        database.run(connection -> upsert(connection, file, lastLine));
    }

    private int lastLineIn(Connection connection, String file) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(selectLastLine);
        statement.setString(1, file);
        ResultSet rows = statement.executeQuery();
        return rows.next() ? rows.getInt("last_line") : 0;
    }

    private int upsert(Connection connection, String file, int lastLine) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(upsertLastLine);
        statement.setString(1, file);
        statement.setInt(2, lastLine);
        return statement.executeUpdate();
    }
}
