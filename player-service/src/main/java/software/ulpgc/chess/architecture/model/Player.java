package software.ulpgc.chess.architecture.model;

import java.util.Optional;

public record Player(String id, String username, Optional<String> accountId, boolean guest) {
    private static final String guestPrefix = "invitado_";
    private static final int guestSuffixLength = 8;

    public static Player registered(String id, String username, String accountId) {
        return new Player(id, username, Optional.of(accountId), false);
    }

    public static Player guest(String id) {
        return new Player(id, guestPrefix + id.substring(0, guestSuffixLength), Optional.empty(), true);
    }

    public Player unlinked() {
        return new Player(id, username, Optional.empty(), guest);
    }
}
