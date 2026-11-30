package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.StatusEvaluator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.MoveDeserializer;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Optional;

public class MoveOperation implements Operation {
    public static final String invalidMoveFormatReason = "Movimiento no válido: indica la casilla de origen y la de destino, por ejemplo e2 y e4";
    public static final String notInProgressReason = "La partida no está en curso";
    public static final String notAPlayerReason = "No juegas en esta partida";
    public static final String notYourTurnReason = "No es tu turno";
    public static final String timeRanOutReason = "Se te ha acabado el tiempo";

    private final GameRepository games;
    private final MoveDeserializer moveDeserializer;
    private final MoveValidator validator;
    private final StatusEvaluator statusEvaluator;
    private final GameEvents gameEvents;
    private final Clock clock;

    public MoveOperation(GameRepository games, MoveDeserializer moveDeserializer, MoveValidator validator,
                         StatusEvaluator statusEvaluator, GameEvents gameEvents, Clock clock) {
        this.games = games;
        this.moveDeserializer = moveDeserializer;
        this.validator = validator;
        this.statusEvaluator = statusEvaluator;
        this.gameEvents = gameEvents;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<Move> move = moveDeserializer.deserialize(input.body());
        if (move.isEmpty()) return Output.badRequest(invalidMoveFormatReason);
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(RetrieveGameOperation.notFoundReason);
        return move(game.get(), player.get(), move.get());
    }

    private Output move(Game game, String player, Move move) {
        if (game.status() != GameStatus.IN_PROGRESS) return Output.conflict(notInProgressReason);
        Optional<Color> color = game.colorOf(player);
        if (color.isEmpty()) return Output.forbidden(notAPlayerReason);
        if (color.get() != game.sideToMove()) return Output.badRequest(notYourTurnReason);
        Instant now = clock.now();
        if (game.clock().hasRunOut(game.sideToMove(), now)) return timeRanOut(game, color.get());
        Optional<String> violation = validator.firstViolation(game.position(), move);
        if (violation.isPresent()) return Output.badRequest(violation.get());
        return play(game, player, move, now);
    }

    private Output timeRanOut(Game game, Color mover) {
        Game timedOut = game.endedAs(GameStatus.TIMEOUT);
        games.save(timedOut);
        gameEvents.gameEnded(timedOut, timedOut.playerOf(mover.opposite()).get());
        return Output.conflict(timeRanOutReason);
    }

    private Output play(Game game, String player, Move move, Instant now) {
        GameStatus status = statusEvaluator.evaluate(game.position().after(move));
        Game played = game.after(move, status, now);
        String json = games.save(played);
        gameEvents.moveMade(played, player, move);
        return Output.ok(json);
    }
}
