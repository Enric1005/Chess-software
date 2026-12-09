package software.ulpgc.chess.architecture.model;

import java.util.Optional;

public record MatchMove(int ply, String from, String to, Optional<String> promotion, String fenAfter) {
}
