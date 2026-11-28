package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.CreateGameOperation;
import software.ulpgc.chess.architecture.operations.ListGamesOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.operations.UpdateGameOperation;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonGameDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;

import java.io.File;
import java.nio.file.Path;

public class Main {
    private static final int port = 8080;
    private static final String defaultDatalakePath = "./datalake";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Javalin.create(Main::init).start(port);
    }

    private static void init(JavalinConfig config) {
        GameStore store = new FileGameStore(new File("games"));
        GameSerializer serializer = new JsonGameSerializer(new FenPositionSerializer());
        GameDeserializer deserializer = new JsonGameDeserializer(
                new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
        IdGenerator idGenerator = new UuidIdGenerator();
        Clock clock = new SystemClock();
        EventPublisher events = new JsonlEventPublisher(datalakePath(), "game", clock);

        config.routes.post("/games", context -> execute(context, new CreateGameOperation(store, serializer, idGenerator, clock, events)));
        config.routes.get("/games", context -> execute(context, new ListGamesOperation(store, serializer, deserializer)));
        config.routes.get("/games/{id}", context -> execute(context, new RetrieveGameOperation(store)));
        config.routes.put("/games/{id}", context -> execute(context, new UpdateGameOperation()));
    }

    private static Path datalakePath() {
        String configured = System.getenv("DATALAKE_PATH");
        return Path.of(configured == null ? defaultDatalakePath : configured);
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
