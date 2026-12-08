package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.UsernameStatus;

public interface PlayerDirectory {
    UsernameStatus statusOf(String username);

    boolean create(String username, String accountId);

    boolean unlink(String username);
}
