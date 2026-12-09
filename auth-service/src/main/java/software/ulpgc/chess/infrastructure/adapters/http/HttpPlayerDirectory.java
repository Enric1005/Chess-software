package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class HttpPlayerDirectory implements PlayerDirectory {
    private static final int ok = 200;
    private static final int created = 201;

    private final ServiceClient playerService;

    public HttpPlayerDirectory(ServiceClient playerService) {
        this.playerService = playerService;
    }

    @Override
    public String playerIdOf(String username) {
        String query = "?username=" + URLEncoder.encode(username, StandardCharsets.UTF_8);
        return playerService.get("/players" + query).jsonIfStatusIs(ok).get("id").getAsString();
    }

    @Override
    public String createGuest() {
        JsonObject guest = new JsonObject();
        guest.addProperty("guest", true);
        return playerService.post("/players", guest).jsonIfStatusIs(created).get("id").getAsString();
    }
}
