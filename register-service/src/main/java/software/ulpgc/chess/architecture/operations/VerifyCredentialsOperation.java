package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.ports.AccountSerializer;
import software.ulpgc.chess.architecture.ports.AccountStore;
import software.ulpgc.chess.architecture.ports.CredentialsDeserializer;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PasswordHasher;

import java.util.Optional;

public class VerifyCredentialsOperation implements Operation {
    public static final String missingReason = "Escribe tu usuario o correo y tu contraseña";
    public static final String wrongReason = "El usuario o la contraseña no son correctos";
    private final CredentialsDeserializer deserializer;
    private final AccountStore store;
    private final PasswordHasher hasher;
    private final AccountSerializer serializer;

    public VerifyCredentialsOperation(CredentialsDeserializer deserializer, AccountStore store, PasswordHasher hasher, AccountSerializer serializer) {
        this.deserializer = deserializer;
        this.store = store;
        this.hasher = hasher;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Credentials> credentials = deserializer.deserialize(input.body());
        if (credentials.isEmpty()) return Output.badRequest(missingReason);
        Optional<Account> account = accountOf(credentials.get());
        if (account.isEmpty() || !hasher.matches(credentials.get().password(), account.get().passwordHash())) return Output.unauthorized(wrongReason);
        return Output.ok(serializer.serialize(account.get()));
    }

    private Optional<Account> accountOf(Credentials credentials) {
        if (credentials.usesEmail()) return store.findByEmail(credentials.login());
        return store.findByUsername(credentials.login());
    }
}
