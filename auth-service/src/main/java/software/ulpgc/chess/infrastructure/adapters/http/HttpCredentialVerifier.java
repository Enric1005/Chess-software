package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.ports.CredentialVerifier;

import java.util.Optional;

public class HttpCredentialVerifier implements CredentialVerifier {
    private static final int ok = 200;
    private static final int unauthorized = 401;

    private final ServiceClient registerService;

    public HttpCredentialVerifier(ServiceClient registerService) {
        this.registerService = registerService;
    }

    @Override
    public Optional<Account> verify(Credentials credentials) {
        ServiceClient.Answer answer = registerService.post("/credentials", jsonOf(credentials));
        if (answer.status() == unauthorized) return Optional.empty();
        return Optional.of(accountIn(answer.jsonIfStatusIs(ok)));
    }

    private JsonObject jsonOf(Credentials credentials) {
        JsonObject json = new JsonObject();
        json.addProperty("login", credentials.login());
        json.addProperty("password", credentials.password());
        return json;
    }

    private Account accountIn(JsonObject json) {
        return new Account(json.get("id").getAsString(), json.get("username").getAsString(), Role.valueOf(json.get("role").getAsString()));
    }
}
