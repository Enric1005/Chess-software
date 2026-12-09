package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchSerializer;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class RetrieveMatchOperation implements Operation {
    public static final String notFoundReason = "La partida no existe o todavía no ha terminado";
    private final MatchStore store;
    private final MatchSerializer serializer;

    public RetrieveMatchOperation(MatchStore store, MatchSerializer serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Match> match = store.find(input.pathParam("id"));
        if (match.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(match.get()));
    }
}
