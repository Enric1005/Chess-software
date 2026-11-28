package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.util.ArrayList;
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

    public Game joinedBy(String blackPlayerId) {
        return new Game(id, whitePlayerId, Optional.of(blackPlayerId), GameStatus.IN_PROGRESS, position, moves, version + 1);
    }

    public Game after(Move move, GameStatus newStatus) {
        List<Move> played = new ArrayList<>(moves);
        played.add(move);
        return new Game(id, whitePlayerId, blackPlayerId, newStatus, position.after(move), played, version + 1);
    }

    public Game endedAs(GameStatus finalStatus) {
        return new Game(id, whitePlayerId, blackPlayerId, finalStatus, position, moves, version + 1);
    }

    public Optional<Color> colorOf(String playerId) {
        if (whitePlayerId.equals(playerId)) return Optional.of(Color.White);
        if (blackPlayerId.equals(Optional.of(playerId))) return Optional.of(Color.Black);
        return Optional.empty();
    }

    public Optional<String> playerOf(Color color) {
        return color == Color.White ? Optional.of(whitePlayerId) : blackPlayerId;
    }
}
