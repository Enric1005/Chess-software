package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.PlayerJoined;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class JoinGameOperation implements Operation {
    public static final String notWaitingReason = "La partida ya tiene dos jugadores";
    public static final String ownGameReason = "No puedes unirte a tu propia partida";

    private final GameRepository games;
    private final Clock clock;
    private final EventPublisher events;

    public JoinGameOperation(GameRepository games, Clock clock, EventPublisher events) {
        this.games = games;
        this.clock = clock;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(RetrieveGameOperation.notFoundReason);
        return join(game.get(), player.get());
    }

    private Output join(Game game, String player) {
        if (game.status() != GameStatus.WAITING) return Output.conflict(notWaitingReason);
        if (game.whitePlayerId().equals(player)) return Output.badRequest(ownGameReason);
        Game joined = game.joinedBy(player, clock.now());
        String json = games.save(joined);
        events.publish(new PlayerJoined(joined.id(), player, clock.now()));
        return Output.ok(json);
    }
}
