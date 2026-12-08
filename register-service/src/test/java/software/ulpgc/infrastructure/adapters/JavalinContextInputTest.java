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
        server = Javalin.create(config -> config.routes.post("/accounts/{id}", context -> {
            Operation.Input input = new JavalinContextInput(context);
            context.result(input.pathParam("id") + "|" + input.body() + "|" + input.queryParam("username").orElse("none"));
        })).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void readsPathParameterBodyAndQueryParameter() throws Exception {
        assertThat(post("/accounts/abc?username=ana", "{}")).isEqualTo("abc|{}|ana");
    }

    @Test
    void aMissingQueryParameterIsEmpty() throws Exception {
        assertThat(post("/accounts/abc", "")).isEqualTo("abc||none");
    }

    private String post(String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path))
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body();
    }
}
