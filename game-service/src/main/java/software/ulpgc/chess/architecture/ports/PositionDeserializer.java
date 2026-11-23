package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Position;

public interface PositionDeserializer {
    Position deserialize(String value);
}
