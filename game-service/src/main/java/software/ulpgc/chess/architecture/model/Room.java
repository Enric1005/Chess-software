package software.ulpgc.chess.architecture.model;

import java.util.Optional;

public record Room(Optional<String> name, Optional<String> code) {

    public static Room unnamedPublic() {
        return new Room(Optional.empty(), Optional.empty());
    }

    public boolean isPrivate() {
        return code.isPresent();
    }
}
