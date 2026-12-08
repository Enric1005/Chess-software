package software.ulpgc.chess.architecture.model;

import java.util.Optional;

public record PlayerRequest(Optional<String> username, Optional<String> accountId, boolean guest) {
}
