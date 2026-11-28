package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class CreateGameOperation implements Operation {
    private final GameStore store;
    private final GameSerializer serializer;
    private final IdGenerator idGenerator;
    private final Clock clock;
    private final EventPublisher events;

    public CreateGameOperation(GameStore store, GameSerializer serializer, IdGenerator idGenerator, Clock clock, EventPublisher events) {
        this.store = store;
        this.serializer = serializer;
        this.idGenerator = idGenerator;
        this.clock = clock;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Game game = Game.waiting(idGenerator.generate(), player.get());
        String json = serializer.serialize(game);
        store.save(game.id(), json);
        events.publish(new GameCreated(game.id(), game.whitePlayerId(), clock.now()));
        return Output.created(json);
    }
}
