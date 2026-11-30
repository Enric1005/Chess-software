package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.util.Optional;

public class ClaimTimeoutOperation implements Operation {
    public static final String yourTurnReason = "Es tu turno: no puedes reclamar por tiempo";
    public static final String opponentStillOnTimeReason = "Tu rival todavía tiene tiempo";

    private final GameRepository games;
    private final GameEvents gameEvents;
    private final Clock clock;

    public ClaimTimeoutOperation(GameRepository games, GameEvents gameEvents, Clock clock) {
        this.games = games;
        this.gameEvents = gameEvents;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(RetrieveGameOperation.notFoundReason);
        return claim(game.get(), player.get());
    }

    private Output claim(Game game, String player) {
        if (game.status() != GameStatus.IN_PROGRESS) return Output.conflict(MoveOperation.notInProgressReason);
        Optional<Color> color = game.colorOf(player);
        if (color.isEmpty()) return Output.forbidden(MoveOperation.notAPlayerReason);
        if (color.get() == game.sideToMove()) return Output.badRequest(yourTurnReason);
        if (!opponentIsOutOfTime(game, clock.now())) return Output.conflict(opponentStillOnTimeReason);
        Game timedOut = game.endedAs(GameStatus.TIMEOUT);
        String json = games.save(timedOut);
        gameEvents.gameEnded(timedOut, player);
        return Output.ok(json);
    }

    private boolean opponentIsOutOfTime(Game game, Instant now) {
        return game.clock().hasRunOut(game.sideToMove(), now) || game.clock().isInactive(now);
    }
}
