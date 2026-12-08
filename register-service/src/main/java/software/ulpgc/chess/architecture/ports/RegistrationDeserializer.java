package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Registration;

import java.util.Optional;

public interface RegistrationDeserializer {
    Optional<Registration> deserialize(String body);
}
