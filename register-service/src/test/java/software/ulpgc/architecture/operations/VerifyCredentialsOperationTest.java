package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.operations.VerifyCredentialsOperation;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PasswordHasher;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class VerifyCredentialsOperationTest {
    private static final Operation.Output wrong = Operation.Output.unauthorized(VerifyCredentialsOperation.wrongReason);
    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final PasswordHasher hasher = new FakePasswordHasher();

    @BeforeEach
    void addAccount() {
        store.add(Registrations.valid().toAccount("account-1", hasher.hash("12345678")));
    }

    @Test
    void acceptsTheUsername() {
        assertThat(verify("ana", "12345678")).isEqualTo(Operation.Output.ok("account-1"));
    }

    @Test
    void acceptsTheEmail() {
        assertThat(verify("ana@example.com", "12345678")).isEqualTo(Operation.Output.ok("account-1"));
    }

    @Test
    void aWrongPasswordAndAnUnknownAccountGetTheSameAnswer() {
        assertThat(verify("ana", "87654321")).isEqualTo(wrong);
        assertThat(verify("luis", "12345678")).isEqualTo(wrong);
        assertThat(verify("luis@example.com", "12345678")).isEqualTo(wrong);
    }

    @Test
    void requiresLoginAndPassword() {
        assertThat(verify(Optional.empty())).isEqualTo(Operation.Output.badRequest(VerifyCredentialsOperation.missingReason));
    }

    private Operation.Output verify(String login, String password) {
        return verify(Optional.of(new Credentials(login, password)));
    }

    private Operation.Output verify(Optional<Credentials> credentials) {
        return new VerifyCredentialsOperation(body -> credentials, store, hasher, Account::id).execute(FakeInput.empty());
    }
}
