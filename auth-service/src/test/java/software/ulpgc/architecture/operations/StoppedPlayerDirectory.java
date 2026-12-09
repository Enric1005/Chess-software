package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;

public class StoppedPlayerDirectory implements PlayerDirectory {

    @Override
    public String playerIdOf(String username) {
        throw new ServiceUnavailableException("player-service is stopped");
    }

    @Override
    public String createGuest() {
        throw new ServiceUnavailableException("player-service is stopped");
    }
}
