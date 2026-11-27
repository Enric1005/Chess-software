package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

public class UpdateGameOperation implements Operation {
    private static final int notImplemented = 501;

    @Override
    public Output execute(Input input) {
        return new Output(notImplemented, "No se puede realizar todavía");
    }
}
