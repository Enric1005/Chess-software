package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.MatchSerializer;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class ListPlayerMatchesOperation implements Operation {
    public static final String missingPlayerReason = "Indica de qué jugador quieres ver las partidas";
    private final MatchStore store;
    private final MatchSerializer serializer;

    public ListPlayerMatchesOperation(MatchStore store, MatchSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> playerId = input.queryParam("playerId").filter(id -> !id.isBlank());
        if (playerId.isEmpty()) return Output.badRequest(missingPlayerReason);
        return Output.ok(serializer.serializeSummaries(store.findByPlayer(playerId.get())));
    }
}
