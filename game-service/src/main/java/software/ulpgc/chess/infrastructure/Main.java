package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.CreateGameOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.operations.UpdateGameOperation;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;

import java.io.File;

public class Main {
    private static final int port = 8080;

    static void main() {
        Javalin.create(Main::init).start(port);
    }

    private static void init(JavalinConfig config) {
        GameStore store = new FileGameStore(new File("games"));
        IdGenerator idGenerator = new UuidIdGenerator();

        config.routes.post("/games", context -> execute(context, new CreateGameOperation(store, idGenerator)));
        config.routes.get("/games/{id}", context -> execute(context, new RetrieveGameOperation(store)));
        config.routes.put("/games/{id}", context -> execute(context, new UpdateGameOperation()));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.result(output.body());
    }
}
