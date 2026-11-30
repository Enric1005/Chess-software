package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class RetrieveGameOperation implements Operation {
    public static final String notFoundReason = "La partida no existe";

    private final GameRepository games;
    private final GameSerializer serializer;
    private final Clock clock;

    public RetrieveGameOperation(GameRepository games, GameSerializer serializer, Clock clock) {
        this.games = games;
        this.serializer = serializer;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<Game> game = games.find(input.pathParam("id"));
        if (game.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(game.get().clockReadAt(clock.now())));
    }
}
