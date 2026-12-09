package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.operations.RetrieveSessionOperation;
import software.ulpgc.chess.architecture.operations.VerifySessionOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class VerifySessionOperationTest {
    private static final Instant started = Instant.parse("2026-12-09T10:00:00Z");
    private static final Operation.Output expired = Operation.Output.unauthorized(RetrieveSessionOperation.invalidReason);
    private static final Operation.Output missing = Operation.Output.unauthorized(VerifySessionOperation.missingReason);
    private final InMemorySessionStore store = new InMemorySessionStore();

    @Test
    void givesTheIdentityOfAPlayerWithAccount() {
        store.add(Session.ofAccount("token-1", new Account("account-1", "ana", Role.PLAYER), Optional.of("player-1"), started));

        assertThat(verify("Bearer token-1", "POST")).isEqualTo(Operation.Output.noContent(
                Map.of("X-Account-Id", "account-1", "X-Player-Id", "player-1", "X-Role", "PLAYER")));
    }

    @Test
    void givesAGuestNoAccount() {
        store.add(Session.ofGuest("token-1", "guest-1"));

        assertThat(verify("Bearer token-1", "POST").headers())
                .isEqualTo(Map.of("X-Account-Id", "", "X-Player-Id", "guest-1", "X-Role", "PLAYER"));
    }

    @Test
    void letsASpectatorOnlyReadSignOutAndDeleteTheAccount() {
        store.add(Session.ofAccount("token-1", new Account("account-1", "eva", Role.SPECTATOR), Optional.empty(), started));

        assertThat(verify("Bearer token-1", "GET").headers())
                .isEqualTo(Map.of("X-Account-Id", "account-1", "X-Player-Id", "", "X-Role", "SPECTATOR"));
        assertThat(verify("Bearer token-1", "POST")).isEqualTo(Operation.Output.forbidden(VerifySessionOperation.spectatorReason));
        assertThat(verify("Bearer token-1", "PUT").status()).isEqualTo(403);
        assertThat(verify("Bearer token-1", "DELETE").status()).isEqualTo(204);
    }

    @Test
    void asksToSignInWithoutAValidHeader() {
        store.add(Session.ofGuest("token-1", "guest-1"));

        assertThat(new VerifySessionOperation(store, () -> started).execute(FakeInput.empty())).isEqualTo(missing);
        assertThat(verify("token-1", "GET")).isEqualTo(missing);
        assertThat(verify("Basic token-1", "GET")).isEqualTo(missing);
        assertThat(verify("Bearer ", "GET")).isEqualTo(missing);
    }

    @Test
    void rejectsAnUnknownOrExpiredToken() {
        store.add(Session.ofAccount("token-1", new Account("account-1", "ana", Role.PLAYER), Optional.of("player-1"), started));

        assertThat(verify("Bearer token-9", "GET")).isEqualTo(expired);
        assertThat(verifyAt(Instant.parse("2026-12-16T10:00:00Z"), "Bearer token-1", "GET")).isEqualTo(expired);
    }

    private Operation.Output verify(String authorization, String method) {
        return verifyAt(started, authorization, method);
    }

    private Operation.Output verifyAt(Instant now, String authorization, String method) {
        FakeInput input = FakeInput.withHeaders(Map.of("Authorization", authorization, "X-Original-Method", method));
        return new VerifySessionOperation(store, () -> now).execute(input);
    }
}
