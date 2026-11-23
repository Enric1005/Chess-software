package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.*;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;

import java.io.File;

public class Main {

    static void main() {
        Javalin.create(Main::init).start(8080);
    }

    private static void init(JavalinConfig config) {
        GameStore store = new FileGameStore(new File("games"));

        config.routes.get("/",  c -> execute(c, new RetrieveGameOperation(store)));
        config.routes.put("/",  c -> execute(c, new UpdateGameOperation()));
        config.routes.post("/", c -> execute(c, new CreateGameOperation(store)));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }

}
