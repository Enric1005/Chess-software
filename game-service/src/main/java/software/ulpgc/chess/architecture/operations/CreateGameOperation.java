package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class CreateGameOperation implements Operation {
    private final GameRepository games;
    private final IdGenerator idGenerator;
    private final Clock clock;
    private final EventPublisher events;

    public CreateGameOperation(GameRepository games, IdGenerator idGenerator, Clock clock, EventPublisher events) {
        this.games = games;
        this.idGenerator = idGenerator;
        this.clock = clock;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Game game = Game.waiting(idGenerator.generate(), player.get());
        String json = games.save(game);
        events.publish(new GameCreated(game.id(), game.whitePlayerId(), clock.now()));
        return Output.created(json);
    }
}
