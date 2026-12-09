package software.ulpgc.chess.infrastructure;

import java.nio.file.Path;
import java.util.Map;

public record Settings(int port, Path datalakePath, String mysqlUrl, String mysqlUser, String mysqlPassword,
                       String registerServiceUrl, String playerServiceUrl) {
    private static final String defaultPort = "8080";
    private static final String defaultDatalakePath = "./datalake";
    private static final String defaultMysqlUrl = "jdbc:mysql://localhost:3307/auth";
    private static final String defaultMysqlUser = "chess";
    private static final String defaultRegisterServiceUrl = "http://nginx/internal/register-service";
    private static final String defaultPlayerServiceUrl = "http://nginx/internal/player-service";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                Path.of(environment.getOrDefault("DATALAKE_PATH", defaultDatalakePath)),
                environment.getOrDefault("MYSQL_URL", defaultMysqlUrl),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""),
                environment.getOrDefault("REGISTER_SERVICE_URL", defaultRegisterServiceUrl),
                environment.getOrDefault("PLAYER_SERVICE_URL", defaultPlayerServiceUrl));
    }
}
