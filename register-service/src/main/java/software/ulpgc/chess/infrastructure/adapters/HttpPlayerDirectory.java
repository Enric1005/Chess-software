package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class HttpPlayerDirectory implements PlayerDirectory {
    private static final System.Logger logger = System.getLogger(HttpPlayerDirectory.class.getName());
    private static final Duration timeout = Duration.ofSeconds(5);
    private static final int ok = 200;
    private static final int created = 201;
    private static final int notFound = 404;
    private static final int noAnswer = 0;

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build();
    private final String playersUrl;

    public HttpPlayerDirectory(String serviceUrl) {
        this.playersUrl = serviceUrl + "/players";
    }

    @Override
    public UsernameStatus statusOf(String username) {
        String query = "?username=" + URLEncoder.encode(username, StandardCharsets.UTF_8);
        return switch (statusCodeOf(requestTo(playersUrl + query).GET())) {
            case ok -> UsernameStatus.TAKEN;
            case notFound -> UsernameStatus.AVAILABLE;
            default -> UsernameStatus.UNKNOWN;
        };
    }

    @Override
    public boolean create(String username, String accountId) {
        HttpRequest.BodyPublisher body = HttpRequest.BodyPublishers.ofString(playerJson(username, accountId));
        return statusCodeOf(requestTo(playersUrl).POST(body)) == created;
    }

    private String playerJson(String username, String accountId) {
        JsonObject json = new JsonObject();
        json.addProperty("username", username);
        json.addProperty("accountId", accountId);
        return json.toString();
    }

    private HttpRequest.Builder requestTo(String url) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(timeout);
    }

    private int statusCodeOf(HttpRequest.Builder request) {
        try {
            return client.send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (IOException | InterruptedException exception) {
            logger.log(System.Logger.Level.ERROR, "No se pudo contactar con player-service", exception);
            return noAnswer;
        }
    }
}
