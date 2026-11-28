package software.ulpgc.infrastructure.adapters;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class JavalinContextInputTest {
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = Javalin.create(config -> config.routes.put("/games/{id}", context -> {
            Operation.Input input = new JavalinContextInput(context);
            context.result(input.pathParam("id") + "|" + input.body() + "|" + input.header("X-Player-Id").orElse("none")
                    + "|" + input.queryParam("status").orElse("none"));
        })).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void readsPathParameterBodyAndHeader() throws Exception {
        HttpResponse<String> response = put("/games/abc?status=WAITING", "{\"from\":\"e2\"}", "player-1");

        assertThat(response.body()).isEqualTo("abc|{\"from\":\"e2\"}|player-1|WAITING");
    }

    @Test
    void missingHeaderIsEmpty() throws Exception {
        HttpResponse<String> response = put("/games/abc", "", null);

        assertThat(response.body()).isEqualTo("abc||none|none");
    }

    private HttpResponse<String> put(String path, String body, String playerId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path))
                .PUT(HttpRequest.BodyPublishers.ofString(body));
        if (playerId != null) request.header("X-Player-Id", playerId);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
