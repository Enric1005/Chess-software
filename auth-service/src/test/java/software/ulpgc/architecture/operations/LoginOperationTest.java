package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.model.events.SessionStarted;
import software.ulpgc.chess.architecture.operations.LoginOperation;
import software.ulpgc.chess.architecture.operations.support.SessionStarter;
import software.ulpgc.chess.architecture.ports.CredentialVerifier;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class LoginOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private static final Instant inSevenDays = Instant.parse("2026-12-15T10:00:00Z");
    private static final Optional<Credentials> credentials = Optional.of(new Credentials("ana", "12345678"));
    private static final Operation.Output unavailable = Operation.Output.unavailable(LoginOperation.unavailableReason);
    private final InMemorySessionStore store = new InMemorySessionStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final PlayerDirectory players = username -> "player of " + username;

    @Test
    void startsTheSessionOfAPlayer() {
        Operation.Output output = login(credentials, accepting(Role.PLAYER), players);

        assertThat(output).isEqualTo(Operation.Output.created("token-1"));
        assertThat(store.find("token-1")).contains(
                new Session("token-1", Optional.of("account-1"), Optional.of("player of ana"), Role.PLAYER, Optional.of(inSevenDays)));
        assertThat(publisher.published()).containsExactly(new SessionStarted("account-1", "player of ana", Role.PLAYER, now));
    }

    @Test
    void startsTheSessionOfASpectatorWithoutAskingForItsPlayer() {
        Operation.Output output = login(credentials, accepting(Role.SPECTATOR), LoginOperationTest::noPlayers);

        assertThat(output).isEqualTo(Operation.Output.created("token-1"));
        assertThat(store.find("token-1")).contains(
                new Session("token-1", Optional.of("account-1"), Optional.empty(), Role.SPECTATOR, Optional.of(inSevenDays)));
        assertThat(publisher.published()).containsExactly(new SessionStarted("account-1", null, Role.SPECTATOR, now));
    }

    @Test
    void rejectsWrongCredentials() {
        assertNotStarted(login(credentials, rejected -> Optional.empty(), players), Operation.Output.unauthorized(LoginOperation.wrongReason));
    }

    @Test
    void requiresLoginAndPassword() {
        assertNotStarted(login(Optional.empty(), accepting(Role.PLAYER), players), Operation.Output.badRequest(LoginOperation.missingReason));
    }

    @Test
    void doesNotStartWhenAnotherServiceDoesNotAnswer() {
        assertNotStarted(login(credentials, LoginOperationTest::noVerifier, players), unavailable);
        assertNotStarted(login(credentials, accepting(Role.PLAYER), LoginOperationTest::noPlayers), unavailable);
    }

    private void assertNotStarted(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(store.find("token-1")).isEmpty();
        assertThat(publisher.published()).isEmpty();
    }

    private Operation.Output login(Optional<Credentials> credentials, CredentialVerifier verifier, PlayerDirectory directory) {
        return new LoginOperation(body -> credentials, verifier, directory, () -> "token-1", () -> now,
                new SessionStarter(store, publisher, () -> now), Session::token).execute(FakeInput.empty());
    }

    private static CredentialVerifier accepting(Role role) {
        return credentials -> Optional.of(new Account("account-1", credentials.login(), role));
    }

    private static Optional<Account> noVerifier(Credentials credentials) {
        throw new ServiceUnavailableException("register-service is stopped");
    }

    private static String noPlayers(String username) {
        throw new ServiceUnavailableException("player-service is stopped");
    }
}
