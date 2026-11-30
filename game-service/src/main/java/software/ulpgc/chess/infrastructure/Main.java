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
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.JoinGameOperation;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.ListGamesOperation;
import software.ulpgc.chess.architecture.operations.ResignOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.MatchArchive;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JsonGameDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonMoveDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;
import software.ulpgc.chess.infrastructure.adapters.SystemClock;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileMatchArchive;

import java.io.File;
import java.nio.file.Path;

public class Main {
    private static final int port = 8080;
    private static final String defaultDatalakePath = "./datalake";
    private static final String defaultMatchArchivePath = "data/matches";
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";

    static void main() {
        Javalin.create(Main::init).start(port);
    }

    private static void init(JavalinConfig config) {
        GameStore store = new FileGameStore(new File("games"));
        PositionSerializer positionSerializer = new FenPositionSerializer();
        GameSerializer serializer = new JsonGameSerializer(positionSerializer);
        GameDeserializer deserializer = new JsonGameDeserializer(
                new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
        IdGenerator idGenerator = new UuidIdGenerator();
        Clock clock = new SystemClock();
        EventPublisher events = new JsonlEventPublisher(datalakePath(), "game", clock);
        GameRepository games = new GameRepository(store, serializer, deserializer);
        MatchArchive archive = new FileMatchArchive(Path.of(defaultMatchArchivePath), serializer);
        GameEvents gameEvents = new GameEvents(events, archive, clock, positionSerializer);
        MoveValidator validator = ChessRules.validator();
        StatusEvaluator statusEvaluator = ChessRules.statusEvaluator();

        config.routes.post("/games", context -> execute(context, new CreateGameOperation(games, idGenerator, clock, events)));
        config.routes.get("/games", context -> execute(context, new ListGamesOperation(store, serializer, deserializer)));
        config.routes.get("/games/{id}", context -> execute(context, new RetrieveGameOperation(games, serializer, clock)));
        config.routes.post("/games/{id}/join", context -> execute(context, new JoinGameOperation(games, clock, events)));
        config.routes.post("/games/{id}/moves", context -> execute(context,
                new MoveOperation(games, new JsonMoveDeserializer(), validator, statusEvaluator, gameEvents, clock)));
        config.routes.post("/games/{id}/resign", context -> execute(context, new ResignOperation(games, gameEvents)));
        config.routes.post("/games/{id}/abandon", context -> execute(context, new AbandonOperation(games, gameEvents)));
        config.routes.post("/games/{id}/claim-timeout", context -> execute(context, new ClaimTimeoutOperation(games, gameEvents, clock)));
    }

    private static Path datalakePath() {
        String configured = System.getenv("DATALAKE_PATH");
        return Path.of(configured == null ? defaultDatalakePath : configured);
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status());
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }
}
