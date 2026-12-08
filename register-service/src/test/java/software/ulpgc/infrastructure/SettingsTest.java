package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.Settings;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesDefaultsForLocalDevelopment() {
        assertThat(Settings.from(Map.of()))
                .isEqualTo(new Settings(8080, Path.of("./datalake"), "jdbc:mysql://localhost:3307/register", "chess", "", "http://nginx/internal/player-service"));
    }

    @Test
    void readsEachValueFromTheEnvironment() {
        Settings settings = Settings.from(Map.of(
                "PORT", "9090", "DATALAKE_PATH", "/datalake",
                "MYSQL_URL", "jdbc:mysql://mysql:3306/register", "MYSQL_USER", "user", "MYSQL_PASSWORD", "secret",
                "PLAYER_SERVICE_URL", "http://localhost:8081"));

        assertThat(settings).isEqualTo(new Settings(9090, Path.of("/datalake"), "jdbc:mysql://mysql:3306/register", "user", "secret", "http://localhost:8081"));
    }
}
