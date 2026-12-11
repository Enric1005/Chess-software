package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record Game(String id, String whitePlayerId, Optional<String> blackPlayerId, GameStatus status,
                   Position position, List<Move> moves, GameClock clock, Room room, int version) {

    public Game {
        moves = List.copyOf(moves);
    }

    public static Game waiting(String id, String whitePlayerId) {
        return waiting(id, whitePlayerId, GameClock.limitedTo(GameClock.defaultLimit));
    }

    public static Game waiting(String id, String whitePlayerId, GameClock clock) {
        return waiting(id, whitePlayerId, clock, Room.unnamedPublic());
    }

    public static Game waiting(String id, String whitePlayerId, GameClock clock, Room room) {
        return new Game(id, whitePlayerId, Optional.empty(), GameStatus.WAITING, Position.initial(), List.of(), clock, room, 0);
    }

    public Game joinedBy(String blackPlayerId, Instant now) {
        return new Game(id, whitePlayerId, Optional.of(blackPlayerId), GameStatus.IN_PROGRESS, position, moves,
                clock.startedAt(now), room, version + 1);
    }

    public Game after(Move move, GameStatus newStatus, Instant now) {
        List<Move> played = new ArrayList<>(moves);
        played.add(move);
        return new Game(id, whitePlayerId, blackPlayerId, newStatus, position.after(move), played,
                clock.afterMoveBy(sideToMove(), now), room, version + 1);
    }

    public Game endedAs(GameStatus finalStatus) {
        return new Game(id, whitePlayerId, blackPlayerId, finalStatus, position, moves, clock, room, version + 1);
    }

    public Game clockReadAt(Instant now) {
        if (status != GameStatus.IN_PROGRESS) return this;
        return new Game(id, whitePlayerId, blackPlayerId, status, position, moves, clock.readAt(sideToMove(), now), room, version);
    }

    public boolean isHiddenFrom(String playerId) {
        return status == GameStatus.WAITING && room.isPrivate() && !whitePlayerId.equals(playerId);
    }

    public Color sideToMove() {
        return position.state().side();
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
