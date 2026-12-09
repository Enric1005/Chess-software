package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;

import java.util.Optional;

public interface CredentialVerifier {
    Optional<Account> verify(Credentials credentials);
}
