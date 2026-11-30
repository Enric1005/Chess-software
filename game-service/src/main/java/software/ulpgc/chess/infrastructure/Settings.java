package software.ulpgc.chess.infrastructure;

import java.nio.file.Path;
import java.util.Map;

public record Settings(int port, Path datalakePath, Path gamesPath, Path matchesPath) {
    private static final String defaultPort = "8080";
    private static final String defaultDatalakePath = "./datalake";
    private static final String defaultGamesPath = "games";
    private static final String defaultMatchesPath = "data/matches";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                Path.of(environment.getOrDefault("DATALAKE_PATH", defaultDatalakePath)),
                Path.of(environment.getOrDefault("GAMES_PATH", defaultGamesPath)),
                Path.of(environment.getOrDefault("MATCHES_PATH", defaultMatchesPath)));
    }
}
