package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.SessionStore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemorySessionStore implements SessionStore {
    private final Map<String, Session> sessions = new LinkedHashMap<>();

    @Override
    public Optional<Session> find(String token) {
        return Optional.ofNullable(sessions.get(token));
    }

    @Override
    public void add(Session session) {
        sessions.put(session.token(), session);
    }

    @Override
    public void remove(String token) {
        sessions.remove(token);
    }
}
