package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerSerializer;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.util.Optional;

public class FindPlayerByUsernameOperation implements Operation {
    public static final String missingUsernameReason = "Indica el nombre de usuario que quieres buscar";
    public static final String notFoundReason = "No hay ningún jugador con ese nombre";
    private final PlayerStore store;
    private final PlayerSerializer serializer;

    public FindPlayerByUsernameOperation(PlayerStore store, PlayerSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> username = input.queryParam("username");
        if (username.isEmpty()) return Output.badRequest(missingUsernameReason);
        Optional<Player> player = store.findByUsername(username.get());
        if (player.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(player.get()));
    }
}
