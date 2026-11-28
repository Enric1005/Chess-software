package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Move;

import java.util.Optional;

public interface MoveDeserializer {
    Optional<Move> deserialize(String body);
}
