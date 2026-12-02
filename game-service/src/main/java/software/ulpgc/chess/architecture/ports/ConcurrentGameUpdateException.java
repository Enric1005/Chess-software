package software.ulpgc.chess.architecture.ports;

public class ConcurrentGameUpdateException extends RuntimeException {

    public ConcurrentGameUpdateException(String gameId, int version) {
        super("Game " + gameId + " changed before saving version " + version);
    }
}
