package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.PlayerDirectory;

public class FakePlayerDirectory implements PlayerDirectory {

    @Override
    public String playerIdOf(String username) {
        return "player of " + username;
    }

    @Override
    public String createGuest() {
        return "guest-1";
    }
}
