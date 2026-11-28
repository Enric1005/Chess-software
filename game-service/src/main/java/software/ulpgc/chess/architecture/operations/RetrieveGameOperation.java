package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class RetrieveGameOperation implements Operation {
    public static final String notFoundReason = "La partida no existe";

    private final GameStore store;

    public RetrieveGameOperation(GameStore store) {
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> game = store.load(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(game.get());
    }
}
