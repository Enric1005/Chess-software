package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.SessionSerializer;

import java.time.Instant;

public class JsonSessionSerializer implements SessionSerializer {

    @Override
    public String serialize(Session session) {
        JsonObject json = new JsonObject();
        json.addProperty("token", session.token());
        json.addProperty("accountId", session.accountId().orElse(null));
        json.addProperty("playerId", session.playerId().orElse(null));
        json.addProperty("role", session.role().name());
        json.addProperty("expiresAt", session.expiresAt().map(Instant::toString).orElse(null));
        return json.toString();
    }
}
