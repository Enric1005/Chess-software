package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.PasswordHasher;

public class FakePasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {
        return "hash of " + password;
    }

    @Override
    public boolean matches(String password, String hash) {
        return hash(password).equals(hash);
    }
}
