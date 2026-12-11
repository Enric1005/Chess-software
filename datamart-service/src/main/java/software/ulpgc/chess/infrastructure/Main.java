package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.operations.ListOpeningStatsOperation;
import software.ulpgc.chess.architecture.operations.ProcessDatalakeOperation;
import software.ulpgc.chess.architecture.operations.RetrievePlayerStatsOperation;
import software.ulpgc.chess.architecture.operations.support.GameFactProjection;
import software.ulpgc.chess.architecture.operations.support.OpeningStatsProjection;
import software.ulpgc.chess.architecture.operations.support.PlayerStatsProjection;
import software.ulpgc.chess.architecture.ports.GameFactStore;
import software.ulpgc.chess.architecture.ports.OpeningStatsStore;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerStatsStore;
import software.ulpgc.chess.architecture.ports.Projection;
import software.ulpgc.chess.architecture.ports.StatsSerializer;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonStatsSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventReader;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlGameFactStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlOffsetStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlOpeningStatsStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlPlayerStatsStore;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final System.Logger logger = System.getLogger(Main.class.getName());
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        MySqlDatabase database = new MySqlDatabase(settings.mysqlUrl(), settings.mysqlUser(), settings.mysqlPassword());
        GameFactStore facts = new MySqlGameFactStore(database).createTableIfMissing();
        PlayerStatsStore players = new MySqlPlayerStatsStore(database).createTableIfMissing();
        OpeningStatsStore openings = new MySqlOpeningStatsStore(database).createTableIfMissing();
        List<Projection> projections = List.of(
                new GameFactProjection(facts), new PlayerStatsProjection(facts, players), new OpeningStatsProjection(facts, openings));
        ProcessDatalakeOperation processing = new ProcessDatalakeOperation(
                new JsonlEventReader(settings.datalakePath()), new MySqlOffsetStore(database).createTableIfMissing(), projections);
        Javalin.create(config -> init(config, processing, players, openings)).start(settings.port());
        schedule(processing, settings.processIntervalSeconds());
    }

    private static void init(JavalinConfig config, ProcessDatalakeOperation processing, PlayerStatsStore players, OpeningStatsStore openings) {
        StatsSerializer serializer = new JsonStatsSerializer();
        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/process", context -> execute(context, processing));
        config.routes.get("/stats/players/{id}", context -> execute(context, new RetrievePlayerStatsOperation(processing, players, serializer)));
        config.routes.get("/stats/openings", context -> execute(context, new ListOpeningStatsOperation(processing, openings, serializer)));
    }

    private static void schedule(ProcessDatalakeOperation processing, int intervalSeconds) {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(() -> processSafely(processing), 0, intervalSeconds, TimeUnit.SECONDS);
    }

    private static void processSafely(ProcessDatalakeOperation processing) {
        try {
            processing.processPending();
        } catch (RuntimeException exception) {
            logger.log(System.Logger.Level.ERROR, "No se pudo procesar el datalake", exception);
        }
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
