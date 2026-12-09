package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.model.events.SessionEnded;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.SessionStore;

import java.util.Optional;

public class LogoutOperation implements Operation {
    private final SessionStore store;
    private final EventPublisher publisher;
    private final Clock clock;

    public LogoutOperation(SessionStore store, EventPublisher publisher, Clock clock) {
        this.store = store;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<Session> session = store.find(input.pathParam("token"));
        if (session.isPresent()) end(session.get());
        return Output.noContent();
    }

    private void end(Session session) {
        store.remove(session.token());
        publisher.publish(new SessionEnded(session.accountId().orElse(null), session.playerId().orElse(null), session.role(), clock.now()));
    }
}
