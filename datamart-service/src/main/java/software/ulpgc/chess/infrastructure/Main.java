package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;

public class Main {
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(Main::init).start(settings.port());
    }

    private static void init(JavalinConfig config) {
        config.routes.get("/health", context -> execute(context, new HealthOperation()));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
