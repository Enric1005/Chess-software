package software.ulpgc.infrastructure.adapters.http;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;
import software.ulpgc.chess.infrastructure.adapters.http.HttpPlayerDirectory;
import software.ulpgc.chess.infrastructure.adapters.http.ServiceClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpPlayerDirectoryTest {

    @Test
    void findsThePlayerByUsername() throws IOException {
        try (FakeService service = FakeService.answering(200, "{\"id\":\"player-1\",\"username\":\"ana\"}")) {
            assertThat(directoryOf(service).playerIdOf("ana")).isEqualTo("player-1");
            assertThat(service.requests()).containsExactly("GET /players?username=ana ");
        }
    }

    @Test
    void aMissingPlayerIsUnavailable() throws IOException {
        try (FakeService service = FakeService.answering(404, "")) {
            assertThatThrownBy(() -> directoryOf(service).playerIdOf("ana")).isInstanceOf(ServiceUnavailableException.class);
        }
    }

    private static PlayerDirectory directoryOf(FakeService service) {
        return new HttpPlayerDirectory(new ServiceClient(service.url()));
    }
}
