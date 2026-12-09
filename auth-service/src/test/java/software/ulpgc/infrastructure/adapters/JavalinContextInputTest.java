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
        server = Javalin.create(config -> config.routes.post("/sessions/{token}", context -> context.result(bodyAndToken(new JavalinContextInput(context))))).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void readsTheBodyAndThePathParameter() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + "/sessions/abc"))
                .POST(HttpRequest.BodyPublishers.ofString("{}")).build();

        assertThat(HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body()).isEqualTo("{}|abc|none");
    }

    @Test
    void readsAHeader() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + "/sessions/abc"))
                .header("Authorization", "Bearer abc")
                .POST(HttpRequest.BodyPublishers.ofString("")).build();

        assertThat(HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body()).isEqualTo("|abc|Bearer abc");
    }

    private static String bodyAndToken(JavalinContextInput input) {
        return input.body() + "|" + input.pathParam("token") + "|" + input.header("Authorization").orElse("none");
    }
}
