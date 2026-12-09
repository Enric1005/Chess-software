package software.ulpgc.chess.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.ports.Operation;

public class JavalinContextInput implements Operation.Input {
    private final Context context;

    public JavalinContextInput(Context context) {
        this.context = context;
    }

    @Override
    public String body() {
        return context.body();
    }

    @Override
    public String pathParam(String name) {
        return context.pathParam(name);
    }
}
