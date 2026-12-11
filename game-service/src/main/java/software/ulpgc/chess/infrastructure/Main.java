package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.domain.ChessRules;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.StatusEvaluator;
import software.ulpgc.chess.architecture.operations.AbandonOperation;
import software.ulpgc.chess.architecture.operations.ClaimTimeoutOperation;
import software.ulpgc.chess.architecture.operations.CreateGameOperation;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.JoinByCodeOperation;
import software.ulpgc.chess.architecture.operations.JoinGameOperation;
import software.ulpgc.chess.architecture.operations.support.GameEntry;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.ListGamesOperation;
import software.ulpgc.chess.architecture.operations.ResignOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.ConcurrentGameUpdateException;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameListener;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.MatchArchive;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.DatalakeListener;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonGameDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonMoveDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.MatchArchiveListener;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.RandomRoomCodeGenerator;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.chess.infrastructure.adapters.http.HttpMatchArchive;
import software.ulpgc.chess.infrastructure.adapters.http.JsonMatchWriter;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileMatchArchive;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlGameStore;

import java.util.List;

public class Main {
    private static final String concurrentUpdateReason = "La partida ha cambiado mientras jugabas: vuelve a intentarlo";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(config -> init(config, settings)).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) {
        PositionSerializer positionSerializer = new FenPositionSerializer();
        GameSerializer serializer = new JsonGameSerializer(positionSerializer);
        GameDeserializer deserializer = new JsonGameDeserializer(
                new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
        GameStore store = gameStoreFor(settings, deserializer);
        IdGenerator idGenerator = new UuidIdGenerator();
        Clock clock = new SystemClock();
        EventPublisher events = new JsonlEventPublisher(settings.datalakePath(), "game", clock);
        GameRepository games = new GameRepository(store, serializer, deserializer);
        MatchArchive archive = matchArchiveFor(settings, serializer, positionSerializer, clock);
        List<GameListener> listeners = List.of(new MatchArchiveListener(archive), new DatalakeListener(events));
        GameEvents gameEvents = new GameEvents(listeners, clock, positionSerializer);
        MoveValidator validator = ChessRules.validator();
        StatusEvaluator statusEvaluator = ChessRules.statusEvaluator();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/games", context -> execute(context, new CreateGameOperation(games, idGenerator, new RandomRoomCodeGenerator(), gameEvents)));
        config.routes.get("/games", context -> execute(context, new ListGamesOperation(games, serializer)));
        config.routes.get("/games/{id}", context -> execute(context, new RetrieveGameOperation(games, serializer, clock)));
        GameEntry entry = new GameEntry(games, clock, gameEvents);
        config.routes.post("/games/join-by-code", context -> execute(context, new JoinByCodeOperation(games, entry)));
        config.routes.post("/games/{id}/join", context -> execute(context, new JoinGameOperation(games, entry)));
        config.routes.post("/games/{id}/moves", context -> execute(context,
                new MoveOperation(games, new JsonMoveDeserializer(), validator, statusEvaluator, gameEvents, clock)));
        config.routes.post("/games/{id}/resign", context -> execute(context, new ResignOperation(games, gameEvents)));
        config.routes.post("/games/{id}/abandon", context -> execute(context, new AbandonOperation(games, gameEvents)));
        config.routes.post("/games/{id}/claim-timeout", context -> execute(context, new ClaimTimeoutOperation(games, gameEvents, clock)));
    }

    private static GameStore gameStoreFor(Settings settings, GameDeserializer deserializer) {
        if (settings.mysqlUrl().isEmpty()) return new FileGameStore(settings.gamesPath().toFile(), deserializer);
        MySqlDatabase database = new MySqlDatabase(settings.mysqlUrl().get(), settings.mysqlUser(), settings.mysqlPassword());
        return new MySqlGameStore(database).createTableIfMissing();
    }

    private static MatchArchive matchArchiveFor(Settings settings, GameSerializer serializer,
                                                PositionSerializer positionSerializer, Clock clock) {
        if (settings.matchServiceUrl().isEmpty()) return new FileMatchArchive(settings.matchesPath(), serializer);
        return new HttpMatchArchive(settings.matchServiceUrl().get(), new JsonMatchWriter(positionSerializer), clock);
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = outputOf(context, operation);
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }

    private static Operation.Output outputOf(Context context, Operation operation) {
        try {
            return operation.execute(new JavalinContextInput(context));
        } catch (ConcurrentGameUpdateException exception) {
            return Operation.Output.conflict(concurrentUpdateReason);
        }
    }
}
