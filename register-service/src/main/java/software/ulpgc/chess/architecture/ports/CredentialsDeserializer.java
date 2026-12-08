package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Credentials;

import java.util.Optional;

public interface CredentialsDeserializer {
    Optional<Credentials> deserialize(String body);
}
