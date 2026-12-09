package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;

import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlDatabaseTest {
    private final MySqlDatabase database =
            new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));

    @Test
    void runsAnActionWithAnOpenConnectionAndReturnsItsResult() {
        int answer = database.run(connection -> {
            ResultSet rows = connection.prepareStatement("SELECT 42").executeQuery();
            rows.next();
            return rows.getInt(1);
        });

        assertThat(answer).isEqualTo(42);
    }

    @Test
    void turnsAnSqlErrorIntoAnIllegalStateException() {
        assertThatThrownBy(() -> database.run(connection -> connection.prepareStatement("SELECT FROM nowhere").executeQuery()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith("MySQL error");
    }
}
