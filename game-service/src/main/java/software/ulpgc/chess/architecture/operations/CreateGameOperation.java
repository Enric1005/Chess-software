package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.RoomCodeGenerator;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public class CreateGameOperation implements Operation {
    public static final String invalidTimeReason = "Tiempo no válido: elige 3, 5, 10 o 15 minutos, o sin límite";
    public static final String longNameReason = "El nombre de la sala puede tener como mucho 30 caracteres";
    public static final String invalidVisibilityReason = "Elige si la sala es pública o privada";
    public static final int maxNameLength = 30;
    private static final String unlimited = "unlimited";
    private static final List<String> allowedMinutes = List.of("3", "5", "10", "15");
    private static final String privateRoom = "true";
    private static final String publicRoom = "false";

    private final GameRepository games;
    private final IdGenerator idGenerator;
    private final RoomCodeGenerator codeGenerator;
    private final GameEvents events;

    public CreateGameOperation(GameRepository games, IdGenerator idGenerator, RoomCodeGenerator codeGenerator, GameEvents events) {
        this.games = games;
        this.idGenerator = idGenerator;
        this.codeGenerator = codeGenerator;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        Optional<GameClock> gameClock = clockFrom(input.queryParam("minutes"));
        if (gameClock.isEmpty()) return Output.badRequest(invalidTimeReason);
        Optional<String> name = nameFrom(input.queryParam("name"));
        if (isTooLong(name)) return Output.badRequest(longNameReason);
        String visibility = input.queryParam("private").orElse(publicRoom);
        if (!visibility.equals(privateRoom) && !visibility.equals(publicRoom)) return Output.badRequest(invalidVisibilityReason);
        return create(player.get(), gameClock.get(), new Room(name, codeFor(visibility)));
    }

    private Output create(String player, GameClock gameClock, Room room) {
        Game game = Game.waiting(idGenerator.generate(), player, gameClock, room);
        String json = games.save(game);
        events.gameCreated(game);
        return Output.created(json);
    }

    private Optional<GameClock> clockFrom(Optional<String> minutes) {
        if (minutes.isEmpty()) return Optional.of(GameClock.limitedTo(GameClock.defaultLimit));
        if (minutes.get().equals(unlimited)) return Optional.of(GameClock.unlimited());
        if (!allowedMinutes.contains(minutes.get())) return Optional.empty();
        return Optional.of(GameClock.limitedTo(Duration.ofMinutes(Long.parseLong(minutes.get()))));
    }

    private Optional<String> nameFrom(Optional<String> name) {
        String stripped = name.orElse("").strip();
        if (stripped.isEmpty()) return Optional.empty();
        return Optional.of(stripped);
    }

    private boolean isTooLong(Optional<String> name) {
        return name.isPresent() && name.get().codePointCount(0, name.get().length()) > maxNameLength;
    }

    private Optional<String> codeFor(String visibility) {
        if (visibility.equals(publicRoom)) return Optional.empty();
        String code = codeGenerator.generate();
        while (games.findByCode(code).isPresent()) {
            code = codeGenerator.generate();
        }
        return Optional.of(code);
    }
}
