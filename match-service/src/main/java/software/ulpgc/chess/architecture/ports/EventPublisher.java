package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.events.DomainEvent;

public interface EventPublisher {
    void publish(DomainEvent event);
}
