package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Session;

public interface SessionSerializer {
    String serialize(Session session);
}
