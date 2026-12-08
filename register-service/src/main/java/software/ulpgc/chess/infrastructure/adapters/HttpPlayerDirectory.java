package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
    private static final Answer noAnswer = new Answer(0, "");

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build();
    private final String playersUrl;

    public HttpPlayerDirectory(String serviceUrl) {
        this.playersUrl = serviceUrl + "/players";
    }

    @Override
    public UsernameStatus statusOf(String username) {
        return switch (playerNamed(username).status()) {
            case ok -> UsernameStatus.TAKEN;
            case notFound -> UsernameStatus.AVAILABLE;
            default -> UsernameStatus.UNKNOWN;
        };
    }

    @Override
    public boolean create(String username, String accountId) {
        return post(playersUrl, playerJson(username, accountId)).status() == created;
    }

    @Override
    public boolean unlink(String username) {
        Answer player = playerNamed(username);
        if (player.status() == notFound) return true;
        if (player.status() != ok) return false;
        return post(playersUrl + "/" + idIn(player.body()) + "/unlink", "").status() == ok;
    }

    private Answer playerNamed(String username) {
        String query = "?username=" + URLEncoder.encode(username, StandardCharsets.UTF_8);
        return send(requestTo(playersUrl + query).GET());
    }

    private Answer post(String url, String body) {
        return send(requestTo(url).POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    private String playerJson(String username, String accountId) {
        JsonObject json = new JsonObject();
        json.addProperty("username", username);
        json.addProperty("accountId", accountId);
        return json.toString();
    }

    private String idIn(String playerJson) {
        return JsonParser.parseString(playerJson).getAsJsonObject().get("id").getAsString();
    }

    private HttpRequest.Builder requestTo(String url) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(timeout);
    }

    private Answer send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
            return new Answer(response.statusCode(), response.body());
        } catch (IOException | InterruptedException exception) {
            logger.log(System.Logger.Level.ERROR, "No se pudo contactar con player-service", exception);
            return noAnswer;
        }
    }

    private record Answer(int status, String body) {
    }
}
