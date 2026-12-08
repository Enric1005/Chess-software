package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.CreatePlayerOperation;
import software.ulpgc.chess.architecture.operations.FindPlayerByUsernameOperation;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.operations.RetrievePlayerOperation;
import software.ulpgc.chess.architecture.operations.UnlinkPlayerOperation;
import software.ulpgc.chess.architecture.operations.support.PlayerEvents;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerRequestDeserializer;
import software.ulpgc.chess.architecture.ports.PlayerSerializer;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonPlayerRequestDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonPlayerSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlPlayerStore;

public class Main {
    private static final String serviceName = "player";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(config -> init(config, settings)).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) {
        Clock clock = new SystemClock();
        IdGenerator idGenerator = new UuidIdGenerator();
        PlayerStore store = new MySqlPlayerStore(databaseFor(settings)).createTableIfMissing();
        PlayerSerializer serializer = new JsonPlayerSerializer();
        PlayerRequestDeserializer deserializer = new JsonPlayerRequestDeserializer();
        PlayerEvents events = new PlayerEvents(new JsonlEventPublisher(settings.datalakePath(), serviceName, clock), clock);

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/players", context -> execute(context, new CreatePlayerOperation(store, deserializer, serializer, idGenerator, events)));
        config.routes.get("/players", context -> execute(context, new FindPlayerByUsernameOperation(store, serializer)));
        config.routes.get("/players/{id}", context -> execute(context, new RetrievePlayerOperation(store, serializer)));
        config.routes.post("/players/{id}/unlink", context -> execute(context, new UnlinkPlayerOperation(store, serializer)));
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
