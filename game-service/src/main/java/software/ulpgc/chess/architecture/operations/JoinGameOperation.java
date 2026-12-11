package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.operations.support.GameEntry;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class JoinGameOperation implements Operation {
    public static final String privateRoomReason = "Esta sala es privada: entra con su código";

    private final GameRepository games;
    private final GameEntry entry;

    public JoinGameOperation(GameRepository games, GameEntry entry) {
        this.games = games;
        this.entry = entry;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(RetrieveGameOperation.notFoundReason);
        if (game.get().isHiddenFrom(player.get())) return Output.forbidden(privateRoomReason);
        return entry.join(game.get(), player.get());
    }
}
