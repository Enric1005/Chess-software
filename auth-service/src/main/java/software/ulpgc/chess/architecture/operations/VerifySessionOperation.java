package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.SessionStore;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class VerifySessionOperation implements Operation {
    public static final String missingReason = "Entra con tu cuenta o como invitado para continuar";
    public static final String spectatorReason = "Como espectador puedes ver las partidas, pero no jugarlas";
    public static final String accountHeader = "X-Account-Id";
    public static final String playerHeader = "X-Player-Id";
    public static final String roleHeader = "X-Role";
    private static final String bearerPrefix = "Bearer ";
    private static final Set<String> spectatorMethods = Set.of("GET", "DELETE");

    private final SessionStore store;
    private final Clock clock;

    public VerifySessionOperation(SessionStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> token = tokenOf(input);
        if (token.isEmpty()) return Output.unauthorized(missingReason);
        Optional<Session> session = store.find(token.get());
        if (session.isEmpty() || !session.get().isValidAt(clock.now())) return Output.unauthorized(RetrieveSessionOperation.invalidReason);
        if (!mayDo(session.get(), originalMethodOf(input))) return Output.forbidden(spectatorReason);
        return Output.noContent(identityOf(session.get()));
    }

    private Optional<String> tokenOf(Input input) {
        Optional<String> authorization = input.header("Authorization");
        if (authorization.isEmpty() || !authorization.get().startsWith(bearerPrefix)) return Optional.empty();
        String token = authorization.get().substring(bearerPrefix.length()).strip();
        return token.isEmpty() ? Optional.empty() : Optional.of(token);
    }

    private String originalMethodOf(Input input) {
        return input.header("X-Original-Method").orElse("");
    }

    private boolean mayDo(Session session, String method) {
        return session.role() != Role.SPECTATOR || spectatorMethods.contains(method);
    }

    private Map<String, String> identityOf(Session session) {
        return Map.of(
                accountHeader, session.accountId().orElse(""),
                playerHeader, session.playerId().orElse(""),
                roleHeader, session.role().name());
    }
}
