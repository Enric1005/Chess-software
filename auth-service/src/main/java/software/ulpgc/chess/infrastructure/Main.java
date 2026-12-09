package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.GuestLoginOperation;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.operations.LoginOperation;
import software.ulpgc.chess.architecture.operations.LogoutOperation;
import software.ulpgc.chess.architecture.operations.RetrieveSessionOperation;
import software.ulpgc.chess.architecture.operations.VerifySessionOperation;
import software.ulpgc.chess.architecture.operations.support.SessionStarter;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.CredentialVerifier;
import software.ulpgc.chess.architecture.ports.CredentialsDeserializer;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.SessionSerializer;
import software.ulpgc.chess.architecture.ports.SessionStore;
import software.ulpgc.chess.architecture.ports.TokenGenerator;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonCredentialsDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonSessionSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.SecureRandomTokenGenerator;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.http.HttpCredentialVerifier;
import software.ulpgc.chess.infrastructure.adapters.http.HttpPlayerDirectory;
import software.ulpgc.chess.infrastructure.adapters.http.ServiceClient;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlSessionStore;

public class Main {
    private static final String serviceName = "auth";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(config -> init(config, settings)).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) {
        Clock clock = new SystemClock();
        TokenGenerator tokenGenerator = new SecureRandomTokenGenerator();
        CredentialVerifier verifier = new HttpCredentialVerifier(new ServiceClient(settings.registerServiceUrl()));
        PlayerDirectory players = new HttpPlayerDirectory(new ServiceClient(settings.playerServiceUrl()));
        SessionStore store = new MySqlSessionStore(databaseFor(settings)).createTableIfMissing();
        EventPublisher publisher = new JsonlEventPublisher(settings.datalakePath(), serviceName, clock);
        SessionStarter sessions = new SessionStarter(store, publisher, clock);
        CredentialsDeserializer deserializer = new JsonCredentialsDeserializer();
        SessionSerializer serializer = new JsonSessionSerializer();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/sessions", context -> execute(context,
                new LoginOperation(deserializer, verifier, players, tokenGenerator, clock, sessions, serializer)));
        config.routes.post("/guests", context -> execute(context, new GuestLoginOperation(players, tokenGenerator, sessions, serializer)));
        config.routes.get("/sessions/{token}", context -> execute(context, new RetrieveSessionOperation(store, clock, serializer)));
        config.routes.get("/verify", context -> execute(context, new VerifySessionOperation(store, clock)));
        config.routes.delete("/sessions/{token}", context -> execute(context, new LogoutOperation(store, publisher, clock)));
    }

    private static MySqlDatabase databaseFor(Settings settings) {
        return new MySqlDatabase(settings.mysqlUrl(), settings.mysqlUser(), settings.mysqlPassword());
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        output.headers().forEach(context::header);
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
