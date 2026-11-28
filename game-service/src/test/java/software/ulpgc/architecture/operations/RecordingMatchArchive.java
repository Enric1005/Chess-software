package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.MatchArchive;

import java.util.ArrayList;
import java.util.List;

public class RecordingMatchArchive implements MatchArchive {
    private final List<Game> archived = new ArrayList<>();

    @Override
    public void archive(Game game) {
        archived.add(game);
    }

    public List<Game> archived() {
        return List.copyOf(archived);
    }
}
