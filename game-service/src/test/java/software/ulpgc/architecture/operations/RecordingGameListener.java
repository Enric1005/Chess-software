package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.ports.GameListener;

import java.util.ArrayList;
import java.util.List;

public class RecordingGameListener implements GameListener {
    private final List<DomainEvent> events = new ArrayList<>();
    private final List<Game> games = new ArrayList<>();

    @Override
    public void onEvent(Game game, DomainEvent event) {
        events.add(event);
        games.add(game);
    }

    public List<DomainEvent> events() {
        return List.copyOf(events);
    }

    public List<Game> games() {
        return List.copyOf(games);
    }
}
