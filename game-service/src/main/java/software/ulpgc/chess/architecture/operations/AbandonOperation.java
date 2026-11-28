package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class AbandonOperation implements Operation {
    public static final String inProgressReason = "Para salir de una partida en curso, ríndete";
    public static final String alreadyFinishedReason = "La partida ya ha terminado";
    public static final String notCreatorReason = "Solo quien creó la sala puede cerrarla";

    private final GameRepository games;
    private final GameEvents gameEvents;

    public AbandonOperation(GameRepository games, GameEvents gameEvents) {
        this.games = games;
        this.gameEvents = gameEvents;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(RetrieveGameOperation.notFoundReason);
        return abandon(game.get(), player.get());
    }

    private Output abandon(Game game, String player) {
        if (game.status() == GameStatus.IN_PROGRESS) return Output.conflict(inProgressReason);
        if (game.status().isFinished()) return Output.conflict(alreadyFinishedReason);
        if (!game.whitePlayerId().equals(player)) return Output.forbidden(notCreatorReason);
        Game abandoned = game.endedAs(GameStatus.ABANDONED);
        String json = games.save(abandoned);
        gameEvents.gameEnded(abandoned, null);
        return Output.ok(json);
    }
}
