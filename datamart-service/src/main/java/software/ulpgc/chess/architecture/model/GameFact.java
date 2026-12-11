package software.ulpgc.chess.architecture.model;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record GameFact(String gameId, String whiteId, Optional<String> blackId, Optional<Instant> startedAt,
                       Optional<Instant> endedAt, Optional<GameResult> result, List<String> openingMoves) {
    public static final int openingLength = 2;

    public GameFact {
        openingMoves = List.copyOf(openingMoves);
    }

    public static GameFact created(String gameId, String whiteId) {
        return new GameFact(gameId, whiteId, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), List.of());
    }

    public GameFact joinedBy(String blackId, Instant at) {
        return new GameFact(gameId, whiteId, Optional.of(blackId), Optional.of(at), endedAt, result, openingMoves);
    }

    public GameFact withMove(String move) {
        if (hasFullOpening()) return this;
        List<String> moves = new ArrayList<>(openingMoves);
        moves.add(move);
        return new GameFact(gameId, whiteId, blackId, startedAt, endedAt, result, moves);
    }

    public GameFact endedWith(Optional<String> winnerId, Instant at) {
        return new GameFact(gameId, whiteId, blackId, startedAt, Optional.of(at), Optional.of(resultFor(winnerId)), openingMoves);
    }

    public boolean wasPlayed() {
        return blackId.isPresent() && result.isPresent();
    }

    public boolean hasFullOpening() {
        return openingMoves.size() == openingLength;
    }

    public String opening() {
        return String.join(" ", openingMoves);
    }

    public List<String> players() {
        return List.of(whiteId, blackId.orElseThrow());
    }

    public long durationSeconds() {
        return Duration.between(startedAt.orElseThrow(), endedAt.orElseThrow()).toSeconds();
    }

    public Outcome outcomeFor(String playerId) {
        GameResult finalResult = result.orElseThrow();
        if (finalResult == GameResult.DRAW) return Outcome.DRAW;
        boolean playsWhite = playerId.equals(whiteId);
        return (finalResult == GameResult.WHITE_WINS) == playsWhite ? Outcome.WIN : Outcome.LOSS;
    }

    private GameResult resultFor(Optional<String> winnerId) {
        if (winnerId.isEmpty()) return GameResult.DRAW;
        return winnerId.get().equals(whiteId) ? GameResult.WHITE_WINS : GameResult.BLACK_WINS;
    }
}
