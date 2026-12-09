package software.ulpgc.infrastructure.adapters.http;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.ports.CredentialVerifier;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;
import software.ulpgc.chess.infrastructure.adapters.http.HttpCredentialVerifier;
import software.ulpgc.chess.infrastructure.adapters.http.ServiceClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpCredentialVerifierTest {
    private static final Credentials credentials = new Credentials("ana", "12345678");

    @Test
    void returnsTheAccountOfValidCredentials() throws IOException {
        try (FakeService service = FakeService.answering(200, "{\"id\":\"account-1\",\"username\":\"ana\",\"role\":\"PLAYER\"}")) {
            assertThat(verifierOf(service).verify(credentials)).contains(new Account("account-1", "ana", Role.PLAYER));
            assertThat(service.requests()).containsExactly("POST /credentials {\"login\":\"ana\",\"password\":\"12345678\"}");
        }
    }

    @Test
    void rejectedCredentialsHaveNoAccount() throws IOException {
        try (FakeService service = FakeService.answering(401, "")) {
            assertThat(verifierOf(service).verify(credentials)).isEmpty();
        }
    }

    @Test
    void anyOtherAnswerIsUnavailable() throws IOException {
        try (FakeService service = FakeService.answering(502, "")) {
            assertThatThrownBy(() -> verifierOf(service).verify(credentials)).isInstanceOf(ServiceUnavailableException.class);
        }
    }

    private static CredentialVerifier verifierOf(FakeService service) {
        return new HttpCredentialVerifier(new ServiceClient(service.url()));
    }
}
