package software.ulpgc.infrastructure.adapters;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.infrastructure.adapters.HttpPlayerDirectory;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HttpPlayerDirectoryTest {
    private HttpServer server;
    private PlayerDirectory directory;
    private int statusCode;
    private int unlinkStatusCode;
    private final List<String> receivedRequests = new ArrayList<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", this::answer);
        server.start();
        directory = new HttpPlayerDirectory("http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort());
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void aFoundPlayerMeansTheUsernameIsTaken() {
        statusCode = 200;

        assertThat(directory.statusOf("ana")).isEqualTo(UsernameStatus.TAKEN);
        assertThat(receivedRequests).containsExactly("GET /players?username=ana ");
    }

    @Test
    void aMissingPlayerMeansTheUsernameIsAvailable() {
        statusCode = 404;

        assertThat(directory.statusOf("ana")).isEqualTo(UsernameStatus.AVAILABLE);
    }

    @Test
    void anyOtherAnswerIsUnknown() {
        statusCode = 502;

        assertThat(directory.statusOf("ana")).isEqualTo(UsernameStatus.UNKNOWN);
    }

    @Test
    void createsThePlayerOfAnAccount() {
        statusCode = 201;

        assertThat(directory.create("ana", "account-1")).isTrue();
        assertThat(receivedRequests).containsExactly("POST /players {\"username\":\"ana\",\"accountId\":\"account-1\"}");
    }

    @Test
    void aRejectedPlayerIsNotCreated() {
        statusCode = 409;

        assertThat(directory.create("ana", "account-1")).isFalse();
    }

    @Test
    void unlinksThePlayerFoundByItsUsername() {
        statusCode = 200;
        unlinkStatusCode = 200;

        assertThat(directory.unlink("ana")).isTrue();
        assertThat(receivedRequests).containsExactly("GET /players?username=ana ", "POST /players/player-1/unlink ");
    }

    @Test
    void aMissingPlayerNeedsNoUnlinking() {
        statusCode = 404;

        assertThat(directory.unlink("ana")).isTrue();
        assertThat(receivedRequests).hasSize(1);
    }

    @Test
    void reportsThatThePlayerWasNotUnlinked() {
        statusCode = 200;
        unlinkStatusCode = 500;
        assertThat(directory.unlink("ana")).isFalse();

        statusCode = 502;
        assertThat(directory.unlink("ana")).isFalse();
    }

    @Test
    void aStoppedServiceIsUnknownAndChangesNothing() {
        server.stop(0);

        assertThat(directory.statusOf("ana")).isEqualTo(UsernameStatus.UNKNOWN);
        assertThat(directory.create("ana", "account-1")).isFalse();
        assertThat(directory.unlink("ana")).isFalse();
    }

    private void answer(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        receivedRequests.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + body);
        byte[] player = "{\"id\":\"player-1\"}".getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(exchange.getRequestURI().getPath().endsWith("/unlink") ? unlinkStatusCode : statusCode, player.length);
        exchange.getResponseBody().write(player);
        exchange.close();
    }
}
