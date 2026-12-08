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
            context.result(input.pathParam("id") + "|" + input.body() + "|" + input.header("X-Account-Id").orElse("none"));
        })).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void readsPathParameterBodyAndHeader() throws Exception {
        assertThat(post(requestWith("{}").header("X-Account-Id", "account-1"))).isEqualTo("abc|{}|account-1");
    }

    @Test
    void aMissingHeaderIsEmpty() throws Exception {
        assertThat(post(requestWith(""))).isEqualTo("abc||none");
    }

    private HttpRequest.Builder requestWith(String body) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + "/accounts/abc"))
                .POST(HttpRequest.BodyPublishers.ofString(body));
    }

    private String post(HttpRequest.Builder request) throws IOException, InterruptedException {
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString()).body();
    }
}
