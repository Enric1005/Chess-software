package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.GameListener;

public class DatalakeListener implements GameListener {
    private final EventPublisher publisher;

    public DatalakeListener(EventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void onEvent(Game game, DomainEvent event) {
        publisher.publish(event);
    }
}
