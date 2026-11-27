package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

public class RetrieveGameOperation implements Operation {
    private static final int ok = 200;

    private final GameStore store;

    public RetrieveGameOperation(GameStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        return new Output(ok, store.load(input.pathParam("id")));
    }
}
