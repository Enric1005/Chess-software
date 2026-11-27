package software.ulpgc.chess.architecture.model;

import java.util.List;
import java.util.Optional;

public record Game(String id, String whitePlayerId, Optional<String> blackPlayerId, GameStatus status,
                   Position position, List<Move> moves, int version) {

    public Game {
        moves = List.copyOf(moves);
    }

    public static Game waiting(String id, String whitePlayerId) {
        return new Game(id, whitePlayerId, Optional.empty(), GameStatus.WAITING, Position.initial(), List.of(), 0);
    }
}
