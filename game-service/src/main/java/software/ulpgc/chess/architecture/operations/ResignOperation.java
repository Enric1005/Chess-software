package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class ResignOperation implements Operation {
    private final GameRepository games;
    private final GameEvents gameEvents;

    public ResignOperation(GameRepository games, GameEvents gameEvents) {
        this.games = games;
        this.gameEvents = gameEvents;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(RetrieveGameOperation.notFoundReason);
        return resign(game.get(), player.get());
    }

    private Output resign(Game game, String player) {
        if (game.status() != GameStatus.IN_PROGRESS) return Output.conflict(MoveOperation.notInProgressReason);
        Optional<Color> color = game.colorOf(player);
        if (color.isEmpty()) return Output.forbidden(MoveOperation.notAPlayerReason);
        Game resigned = game.endedAs(GameStatus.RESIGNED);
        String json = games.save(resigned);
        gameEvents.gameEnded(resigned, resigned.playerOf(color.get().opposite()).get());
        return Output.ok(json);
    }
}
