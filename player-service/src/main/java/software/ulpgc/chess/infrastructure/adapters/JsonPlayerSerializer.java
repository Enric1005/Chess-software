package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.PlayerSerializer;

public class JsonPlayerSerializer implements PlayerSerializer {

    @Override
    public String serialize(Player player) {
        JsonObject json = new JsonObject();
        json.addProperty("id", player.id());
        json.addProperty("username", player.username());
        json.addProperty("accountId", player.accountId().orElse(null));
        json.addProperty("guest", player.guest());
        return json.toString();
    }
}
