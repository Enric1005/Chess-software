package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.Operation.Output;

public class GameEntry {
    public static final String notWaitingReason = "La partida ya tiene dos jugadores";
    public static final String ownGameReason = "No puedes unirte a tu propia partida";

    private final GameRepository games;
    private final Clock clock;
    private final GameEvents events;

    public GameEntry(GameRepository games, Clock clock, GameEvents events) {
        this.games = games;
        this.clock = clock;
        this.events = events;
    }

    public Output join(Game game, String player) {
        if (game.status() != GameStatus.WAITING) return Output.conflict(notWaitingReason);
        if (game.whitePlayerId().equals(player)) return Output.badRequest(ownGameReason);
        Game joined = game.joinedBy(player, clock.now());
        String json = games.save(joined);
        events.playerJoined(joined, player);
        return Output.ok(json);
    }
}
