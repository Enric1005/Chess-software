package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

public class HealthOperation implements Operation {
    public static final String healthy = "{\"status\":\"UP\"}";

    @Override
    public Output execute(Input input) {
        return Output.ok(healthy);
    }
}
