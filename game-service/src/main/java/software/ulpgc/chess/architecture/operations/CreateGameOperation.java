package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.events.GameCreated;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public class CreateGameOperation implements Operation {
    public static final String invalidTimeReason = "Tiempo no válido: elige 3, 5, 10 o 15 minutos, o sin límite";
    private static final String unlimited = "unlimited";
    private static final List<String> allowedMinutes = List.of("3", "5", "10", "15");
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
        Optional<GameClock> gameClock = clockFrom(input.queryParam("minutes"));
        if (gameClock.isEmpty()) return Output.badRequest(invalidTimeReason);
        Game game = Game.waiting(idGenerator.generate(), player.get(), gameClock.get());
        String json = games.save(game);
        events.publish(new GameCreated(game.id(), game.whitePlayerId(), clock.now()));
        return Output.created(json);
    }

    private Optional<GameClock> clockFrom(Optional<String> minutes) {
        if (minutes.isEmpty()) return Optional.of(GameClock.limitedTo(GameClock.defaultLimit));
        if (minutes.get().equals(unlimited)) return Optional.of(GameClock.unlimited());
        if (!allowedMinutes.contains(minutes.get())) return Optional.empty();
        return Optional.of(GameClock.limitedTo(Duration.ofMinutes(Long.parseLong(minutes.get()))));
    }
}
