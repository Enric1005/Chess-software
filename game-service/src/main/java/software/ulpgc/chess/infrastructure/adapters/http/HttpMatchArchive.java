package software.ulpgc.chess.infrastructure.adapters.http;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.MatchArchive;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

public class HttpMatchArchive implements MatchArchive {
    private static final System.Logger logger = System.getLogger(HttpMatchArchive.class.getName());
    private static final Duration timeout = Duration.ofSeconds(5);
    private static final int created = 201;
    private static final int alreadyArchived = 200;

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build();
    private final String matchServiceUrl;
    private final JsonMatchWriter writer;
    private final Clock clock;

    public HttpMatchArchive(String matchServiceUrl, JsonMatchWriter writer, Clock clock) {
        this.matchServiceUrl = matchServiceUrl;
        this.writer = writer;
        this.clock = clock;
    }

    @Override
    public void archive(Game game, Optional<String> winnerPlayerId) {
        try {
            send(writer.write(game, winnerPlayerId, clock.now()).toString());
        } catch (IOException | InterruptedException | IllegalStateException exception) {
            logger.log(System.Logger.Level.ERROR, "No se pudo archivar la partida " + game.id(), exception);
        }
    }

    private void send(String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(matchServiceUrl + "/matches"))
                .timeout(timeout)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != created && response.statusCode() != alreadyArchived) {
            throw new IllegalStateException("match-service answered " + response.statusCode() + ": " + response.body());
        }
    }
}
