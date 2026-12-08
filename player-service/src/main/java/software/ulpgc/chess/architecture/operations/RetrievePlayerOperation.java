package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerSerializer;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.util.Optional;

public class RetrievePlayerOperation implements Operation {
    public static final String notFoundReason = "El jugador no existe";
    private final PlayerStore store;
    private final PlayerSerializer serializer;

    public RetrievePlayerOperation(PlayerStore store, PlayerSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Player> player = store.find(input.pathParam("id"));
        if (player.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(player.get()));
    }
}
