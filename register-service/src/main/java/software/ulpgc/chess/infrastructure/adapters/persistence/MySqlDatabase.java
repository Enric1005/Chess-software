package software.ulpgc.chess.infrastructure.adapters.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlDatabase {
    private final String url;
    private final String user;
    private final String password;

    public MySqlDatabase(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public <T> T run(SqlAction<T> action) {
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            return action.run(connection);
        } catch (SQLException exception) {
            throw new IllegalStateException("MySQL error: " + exception.getMessage(), exception);
        }
    }

    public interface SqlAction<T> {
        T run(Connection connection) throws SQLException;
    }
}
