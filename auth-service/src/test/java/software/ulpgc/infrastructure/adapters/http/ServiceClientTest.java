package software.ulpgc.infrastructure.adapters.http;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;
import software.ulpgc.chess.infrastructure.adapters.http.ServiceClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceClientTest {

    @Test
    void sendsRequestsAndReturnsTheAnswer() throws IOException {
        try (FakeService service = FakeService.answering(200, "{\"id\":\"1\"}")) {
            ServiceClient client = new ServiceClient(service.url());

            assertThat(client.get("/players")).isEqualTo(new ServiceClient.Answer(200, "{\"id\":\"1\"}"));
            assertThat(client.post("/players", new JsonObject()).jsonIfStatusIs(200).get("id").getAsString()).isEqualTo("1");
            assertThat(service.requests()).containsExactly("GET /players ", "POST /players {}");
        }
    }

    @Test
    void anUnexpectedStatusMeansUnavailable() {
        assertThatThrownBy(() -> new ServiceClient.Answer(502, "<html>").jsonIfStatusIs(200)).isInstanceOf(ServiceUnavailableException.class);
    }

    @Test
    void aStoppedServiceIsUnavailable() throws IOException {
        FakeService service = FakeService.answering(200, "");
        ServiceClient client = new ServiceClient(service.url());
        service.close();

        assertThatThrownBy(() -> client.get("/players")).isInstanceOf(ServiceUnavailableException.class);
    }
}
