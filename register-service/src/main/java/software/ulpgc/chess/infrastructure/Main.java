package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.domain.RegistrationValidator;
import software.ulpgc.chess.architecture.operations.CreateAccountOperation;
import software.ulpgc.chess.architecture.operations.DeleteAccountOperation;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.operations.VerifyCredentialsOperation;
import software.ulpgc.chess.architecture.operations.support.AccountEvents;
import software.ulpgc.chess.architecture.operations.support.AccountRegistry;
import software.ulpgc.chess.architecture.ports.AccountSerializer;
import software.ulpgc.chess.architecture.ports.AccountStore;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.CredentialsDeserializer;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PasswordHasher;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;
import software.ulpgc.chess.architecture.ports.RegistrationDeserializer;
import software.ulpgc.chess.infrastructure.adapters.HttpPlayerDirectory;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonAccountSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonCredentialsDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonRegistrationDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.Pbkdf2PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlAccountStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;

public class Main {
    private static final String serviceName = "register";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(config -> init(config, settings)).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) {
        Clock clock = new SystemClock();
        IdGenerator idGenerator = new UuidIdGenerator();
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        AccountStore store = new MySqlAccountStore(databaseFor(settings)).createTableIfMissing();
        PlayerDirectory players = new HttpPlayerDirectory(settings.playerServiceUrl());
        AccountRegistry accounts = new AccountRegistry(store, players);
        AccountEvents events = new AccountEvents(new JsonlEventPublisher(settings.datalakePath(), serviceName, clock), clock);
        RegistrationValidator validator = new RegistrationValidator(clock);
        RegistrationDeserializer registrationDeserializer = new JsonRegistrationDeserializer();
        CredentialsDeserializer credentialsDeserializer = new JsonCredentialsDeserializer();
        AccountSerializer serializer = new JsonAccountSerializer();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/accounts", context -> execute(context,
                new CreateAccountOperation(registrationDeserializer, validator, accounts, hasher, idGenerator, events, serializer)));
        config.routes.delete("/accounts/{id}", context -> execute(context, new DeleteAccountOperation(accounts, events)));
        config.routes.post("/credentials", context -> execute(context,
                new VerifyCredentialsOperation(credentialsDeserializer, store, hasher, serializer)));
    }

    private static MySqlDatabase databaseFor(Settings settings) {
        return new MySqlDatabase(settings.mysqlUrl(), settings.mysqlUser(), settings.mysqlPassword());
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
