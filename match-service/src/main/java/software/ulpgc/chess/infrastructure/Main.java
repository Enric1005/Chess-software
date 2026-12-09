package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.ArchiveMatchOperation;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.operations.ListPlayerMatchesOperation;
import software.ulpgc.chess.architecture.operations.RetrieveMatchOperation;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.MatchDeserializer;
import software.ulpgc.chess.architecture.ports.MatchSerializer;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonMatchDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonMatchSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlMatchStore;

public class Main {
    private static final String serviceName = "match";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(config -> init(config, settings)).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) {
        Clock clock = new SystemClock();
        MatchStore store = new MySqlMatchStore(databaseFor(settings)).createTablesIfMissing();
        MatchSerializer serializer = new JsonMatchSerializer();
        MatchDeserializer deserializer = new JsonMatchDeserializer();
        EventPublisher publisher = new JsonlEventPublisher(settings.datalakePath(), serviceName, clock);

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/matches", context -> execute(context, new ArchiveMatchOperation(store, deserializer, serializer, publisher, clock)));
        config.routes.get("/matches", context -> execute(context, new ListPlayerMatchesOperation(store, serializer)));
        config.routes.get("/matches/{id}", context -> execute(context, new RetrieveMatchOperation(store, serializer)));
    }

    private static MySqlDatabase databaseFor(Settings settings) {
        return new MySqlDatabase(settings.mysqlUrl(), settings.mysqlUser(), settings.mysqlPassword());
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
