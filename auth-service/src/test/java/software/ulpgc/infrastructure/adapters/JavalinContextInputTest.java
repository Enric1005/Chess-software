package software.ulpgc.infrastructure.adapters;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class JavalinContextInputTest {
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = Javalin.create(config -> config.routes.post("/sessions", context -> context.result(new JavalinContextInput(context).body()))).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void readsTheBody() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + "/sessions"))
                .POST(HttpRequest.BodyPublishers.ofString("{}")).build();

        assertThat(HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body()).isEqualTo("{}");
    }
}
