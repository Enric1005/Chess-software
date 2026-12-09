package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.Settings;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesDefaultsForLocalDevelopment() {
        Settings settings = Settings.from(Map.of());

        assertThat(settings.port()).isEqualTo(8080);
        assertThat(settings.datalakePath()).isEqualTo(Path.of("./datalake"));
        assertThat(settings.gamesPath()).isEqualTo(Path.of("games"));
        assertThat(settings.matchesPath()).isEqualTo(Path.of("data/matches"));
        assertThat(settings.matchServiceUrl()).isEmpty();
        assertThat(settings.mysqlUrl()).isEmpty();
        assertThat(settings.mysqlUser()).isEqualTo("chess");
    }

    @Test
    void readsTheMysqlConnectionWhenGiven() {
        Settings settings = Settings.from(Map.of(
                "MYSQL_URL", "jdbc:mysql://mysql:3306/game", "MYSQL_USER", "player", "MYSQL_PASSWORD", "secret"));

        assertThat(settings.mysqlUrl()).contains("jdbc:mysql://mysql:3306/game");
        assertThat(settings.mysqlUser()).isEqualTo("player");
        assertThat(settings.mysqlPassword()).isEqualTo("secret");
    }

    @Test
    void readsEachValueFromTheEnvironment() {
        Settings settings = Settings.from(Map.of(
                "PORT", "9090", "DATALAKE_PATH", "/datalake", "GAMES_PATH", "/data/games", "MATCHES_PATH", "/data/matches",
                "MATCH_SERVICE_URL", "http://nginx/internal/match-service"));

        assertThat(settings.port()).isEqualTo(9090);
        assertThat(settings.datalakePath()).isEqualTo(Path.of("/datalake"));
        assertThat(settings.gamesPath()).isEqualTo(Path.of("/data/games"));
        assertThat(settings.matchesPath()).isEqualTo(Path.of("/data/matches"));
        assertThat(settings.matchServiceUrl()).contains("http://nginx/internal/match-service");
    }
}
