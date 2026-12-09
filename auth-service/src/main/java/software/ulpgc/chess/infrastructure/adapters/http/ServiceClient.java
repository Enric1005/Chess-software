package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.ports.ServiceUnavailableException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ServiceClient {
    private static final System.Logger logger = System.getLogger(ServiceClient.class.getName());
    private static final Duration timeout = Duration.ofSeconds(5);

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build();
    private final String serviceUrl;

    public ServiceClient(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    public Answer get(String path) {
        return send(requestTo(path).GET());
    }

    public Answer post(String path, JsonObject body) {
        return send(requestTo(path).POST(HttpRequest.BodyPublishers.ofString(body.toString())));
    }

    private HttpRequest.Builder requestTo(String path) {
        return HttpRequest.newBuilder(URI.create(serviceUrl + path)).timeout(timeout);
    }

    private Answer send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
            return new Answer(response.statusCode(), response.body());
        } catch (IOException | InterruptedException exception) {
            logger.log(System.Logger.Level.ERROR, "No se pudo contactar con " + serviceUrl, exception);
            throw new ServiceUnavailableException("No answer from " + serviceUrl, exception);
        }
    }

    public record Answer(int status, String body) {

        public JsonObject jsonIfStatusIs(int expectedStatus) {
            if (status != expectedStatus) throw new ServiceUnavailableException("Unexpected status " + status);
            return JsonParser.parseString(body).getAsJsonObject();
        }
    }
}
