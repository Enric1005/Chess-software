package software.ulpgc.chess.infrastructure;

import java.nio.file.Path;
import java.util.Map;

public record Settings(int port, Path datalakePath, String mysqlUrl, String mysqlUser, String mysqlPassword,
                       int processIntervalSeconds) {
    private static final String defaultPort = "8080";
    private static final String defaultDatalakePath = "./datalake";
    private static final String defaultMysqlUrl = "jdbc:mysql://localhost:3307/datamart";
    private static final String defaultMysqlUser = "chess";
    private static final String defaultProcessIntervalSeconds = "30";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                Path.of(environment.getOrDefault("DATALAKE_PATH", defaultDatalakePath)),
                environment.getOrDefault("MYSQL_URL", defaultMysqlUrl),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""),
                Integer.parseInt(environment.getOrDefault("PROCESS_INTERVAL_SECONDS", defaultProcessIntervalSeconds)));
    }
}
