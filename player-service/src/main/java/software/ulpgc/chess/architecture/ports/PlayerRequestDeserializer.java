package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.PlayerRequest;

import java.util.Optional;

public interface PlayerRequestDeserializer {
    Optional<PlayerRequest> deserialize(String body);
}
