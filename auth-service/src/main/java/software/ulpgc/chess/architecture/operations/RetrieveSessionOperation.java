package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.SessionSerializer;
import software.ulpgc.chess.architecture.ports.SessionStore;

import java.util.Optional;

public class RetrieveSessionOperation implements Operation {
    public static final String invalidReason = "Tu sesión ha caducado. Vuelve a entrar";
    private final SessionStore store;
    private final Clock clock;
    private final SessionSerializer serializer;

    public RetrieveSessionOperation(SessionStore store, Clock clock, SessionSerializer serializer) {
        this.store = store;
        this.clock = clock;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Session> session = store.find(input.pathParam("token"));
        if (session.isEmpty() || !session.get().isValidAt(clock.now())) return Output.unauthorized(invalidReason);
        return Output.ok(serializer.serialize(session.get()));
    }
}
