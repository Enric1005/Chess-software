package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.DatalakeEvent;

import java.time.Instant;
import java.util.Map;

public class DatalakeEvents {
    public static final Instant start = Instant.parse("2026-12-11T10:00:00Z");

    public static DatalakeEvent created(String gameId, String whiteId) {
        return new DatalakeEvent("GameCreated", start, Map.of("gameId", gameId, "whitePlayerId", whiteId));
    }

    public static DatalakeEvent joined(String gameId, String blackId, int secondsAfterStart) {
        return new DatalakeEvent("PlayerJoined", start.plusSeconds(secondsAfterStart), Map.of("gameId", gameId, "blackPlayerId", blackId));
    }

    public static DatalakeEvent moved(String gameId, String from, String to) {
        return new DatalakeEvent("MoveMade", start, Map.of("gameId", gameId, "from", from, "to", to));
    }

    public static DatalakeEvent promoted(String gameId, String from, String to, String promotion) {
        return new DatalakeEvent("MoveMade", start, Map.of("gameId", gameId, "from", from, "to", to, "promotion", promotion));
    }

    public static DatalakeEvent wonBy(String gameId, String winnerId, int secondsAfterStart) {
        return new DatalakeEvent("GameEnded", start.plusSeconds(secondsAfterStart), Map.of("gameId", gameId, "status", "CHECKMATE", "winnerPlayerId", winnerId));
    }

    public static DatalakeEvent drawn(String gameId, int secondsAfterStart) {
        return new DatalakeEvent("GameEnded", start.plusSeconds(secondsAfterStart), Map.of("gameId", gameId, "status", "STALEMATE"));
    }

    public static DatalakeEvent abandoned(String gameId) {
        return new DatalakeEvent("GameEnded", start, Map.of("gameId", gameId, "status", "ABANDONED"));
    }
}
