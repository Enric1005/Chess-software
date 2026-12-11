package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.operations.support.GameEntry;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Locale;
import java.util.Optional;

public class JoinByCodeOperation implements Operation {
    public static final String missingCodeReason = "Escribe el código de la sala";
    public static final String unknownCodeReason = "No hay ninguna sala con ese código";

    private final GameRepository games;
    private final GameEntry entry;

    public JoinByCodeOperation(GameRepository games, GameEntry entry) {
        this.games = games;
        this.entry = entry;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> player = PlayerHeader.playerOf(input);
        if (player.isEmpty()) return Output.badRequest(PlayerHeader.missingReason);
        String code = normalized(input.queryParam("code"));
        if (code.isEmpty()) return Output.badRequest(missingCodeReason);
        Optional<Game> game = games.findByCode(code);
        if (game.isEmpty()) return Output.notFound(unknownCodeReason);
        return entry.join(game.get(), player.get());
    }

    private String normalized(Optional<String> code) {
        return code.orElse("").strip().toUpperCase(Locale.ROOT);
    }
}
