package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;

public class CreateGameOperation implements Operation {
    private static final int created = 201;

    private final GameStore store;
    private final IdGenerator idGenerator;

    public CreateGameOperation(GameStore store, IdGenerator idGenerator) {
        this.store = store;
        this.idGenerator = idGenerator;
    }

    @Override
    public Output execute(Input input) {
        String id = idGenerator.generate();
        store.save(id, "");
        return new Output(created, id);
    }
}
