package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.ports.AccountSerializer;

public class JsonAccountSerializer implements AccountSerializer {

    @Override
    public String serialize(Account account) {
        JsonObject json = new JsonObject();
        json.addProperty("id", account.id());
        json.addProperty("username", account.username());
        json.addProperty("role", account.role().name());
        return json.toString();
    }
}
