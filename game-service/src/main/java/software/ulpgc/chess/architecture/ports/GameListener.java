package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.DomainEvent;

public interface GameListener {
    void onEvent(Game game, DomainEvent event);
}
