package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.model.events.SessionStarted;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.SessionStore;

public class SessionStarter {
    private final SessionStore store;
    private final EventPublisher publisher;
    private final Clock clock;

    public SessionStarter(SessionStore store, EventPublisher publisher, Clock clock) {
        this.store = store;
        this.publisher = publisher;
        this.clock = clock;
    }

    public void start(Session session) {
        store.add(session);
        publisher.publish(new SessionStarted(session.accountId().orElse(null), session.playerId().orElse(null), session.role(), clock.now()));
    }
}
