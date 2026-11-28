package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public final class PlayerHeader {
    public static final String name = "X-Player-Id";
    public static final String missingReason = "Falta la cabecera X-Player-Id con el identificador del jugador";

    private PlayerHeader() {
    }

    public static Optional<String> playerOf(Operation.Input input) {
        Optional<String> header = input.header(name);
        if (header.isEmpty() || header.get().isBlank()) return Optional.empty();
        return Optional.of(header.get().strip());
    }
}
