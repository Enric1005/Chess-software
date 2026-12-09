package software.ulpgc.chess.architecture.ports;

public interface PlayerDirectory {
    String playerIdOf(String username);

    String createGuest();
}
