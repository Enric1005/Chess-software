package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Match;

import java.util.Optional;

public interface MatchDeserializer {
    Optional<Match> deserialize(String body);
}
