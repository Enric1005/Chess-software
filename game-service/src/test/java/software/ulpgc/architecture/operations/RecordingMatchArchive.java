package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.MatchArchive;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecordingMatchArchive implements MatchArchive {
    private final List<Game> archived = new ArrayList<>();
    private final List<Optional<String>> winners = new ArrayList<>();

    @Override
    public void archive(Game game, Optional<String> winnerPlayerId) {
        archived.add(game);
        winners.add(winnerPlayerId);
    }

    public List<Game> archived() {
        return List.copyOf(archived);
    }

    public List<Optional<String>> winners() {
        return List.copyOf(winners);
    }
}
