package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.operations.support.SessionStarter;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.CredentialVerifier;
import software.ulpgc.chess.architecture.ports.CredentialsDeserializer;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;
import software.ulpgc.chess.architecture.ports.SessionSerializer;
import software.ulpgc.chess.architecture.ports.TokenGenerator;

import java.util.Optional;

public class LoginOperation implements Operation {
    public static final String missingReason = "Escribe tu usuario o correo y tu contraseña";
    public static final String wrongReason = "El usuario o la contraseña no son correctos";
    public static final String unavailableReason = "No se ha podido iniciar sesión. Inténtalo de nuevo en unos minutos";
    private final CredentialsDeserializer deserializer;
    private final CredentialVerifier verifier;
    private final PlayerDirectory players;
    private final TokenGenerator tokenGenerator;
    private final Clock clock;
    private final SessionStarter sessions;
    private final SessionSerializer serializer;

    public LoginOperation(CredentialsDeserializer deserializer, CredentialVerifier verifier, PlayerDirectory players,
                          TokenGenerator tokenGenerator, Clock clock, SessionStarter sessions, SessionSerializer serializer) {
        this.deserializer = deserializer;
        this.verifier = verifier;
        this.players = players;
        this.tokenGenerator = tokenGenerator;
        this.clock = clock;
        this.sessions = sessions;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        try {
            return login(deserializer.deserialize(input.body()));
        } catch (ServiceUnavailableException exception) {
            return Output.unavailable(unavailableReason);
        }
    }

    private Output login(Optional<Credentials> credentials) {
        if (credentials.isEmpty()) return Output.badRequest(missingReason);
        Optional<Account> account = verifier.verify(credentials.get());
        if (account.isEmpty()) return Output.unauthorized(wrongReason);
        Session session = Session.ofAccount(tokenGenerator.generate(), account.get(), playerIdOf(account.get()), clock.now());
        sessions.start(session);
        return Output.created(serializer.serialize(session));
    }

    private Optional<String> playerIdOf(Account account) {
        if (account.role() == Role.SPECTATOR) return Optional.empty();
        return Optional.of(players.playerIdOf(account.username()));
    }
}
