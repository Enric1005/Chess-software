package software.ulpgc.chess.infrastructure;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

public record Settings(int port, Path datalakePath, Path gamesPath, Path matchesPath, Optional<String> matchServiceUrl,
                       Optional<String> mysqlUrl, String mysqlUser, String mysqlPassword) {
    private static final String defaultPort = "8080";
    private static final String defaultDatalakePath = "./datalake";
    private static final String defaultGamesPath = "games";
    private static final String defaultMatchesPath = "data/matches";
    private static final String defaultMysqlUser = "chess";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                Path.of(environment.getOrDefault("DATALAKE_PATH", defaultDatalakePath)),
                Path.of(environment.getOrDefault("GAMES_PATH", defaultGamesPath)),
                Path.of(environment.getOrDefault("MATCHES_PATH", defaultMatchesPath)),
                Optional.ofNullable(environment.get("MATCH_SERVICE_URL")),
                Optional.ofNullable(environment.get("MYSQL_URL")),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""));
    }
}
