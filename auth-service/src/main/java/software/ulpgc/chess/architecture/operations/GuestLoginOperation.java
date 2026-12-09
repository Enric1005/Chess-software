package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.operations.support.SessionStarter;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;
import software.ulpgc.chess.architecture.ports.SessionSerializer;
import software.ulpgc.chess.architecture.ports.TokenGenerator;

public class GuestLoginOperation implements Operation {
    public static final String unavailableReason = "No se ha podido entrar como invitado. Inténtalo de nuevo en unos minutos";
    private final PlayerDirectory players;
    private final TokenGenerator tokenGenerator;
    private final SessionStarter sessions;
    private final SessionSerializer serializer;

    public GuestLoginOperation(PlayerDirectory players, TokenGenerator tokenGenerator, SessionStarter sessions, SessionSerializer serializer) {
        this.players = players;
        this.tokenGenerator = tokenGenerator;
        this.sessions = sessions;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        try {
            return start(Session.ofGuest(tokenGenerator.generate(), players.createGuest()));
        } catch (ServiceUnavailableException exception) {
            return Output.unavailable(unavailableReason);
        }
    }

    private Output start(Session session) {
        sessions.start(session);
        return Output.created(serializer.serialize(session));
    }
}
