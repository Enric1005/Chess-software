package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Session;

import java.util.Optional;

public interface SessionStore {
    Optional<Session> find(String token);

    void add(Session session);

    void remove(String token);
}
