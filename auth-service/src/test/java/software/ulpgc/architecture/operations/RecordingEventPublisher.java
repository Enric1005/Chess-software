package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.ports.EventPublisher;

import java.util.ArrayList;
import java.util.List;

public class RecordingEventPublisher implements EventPublisher {
    private final List<DomainEvent> published = new ArrayList<>();

    @Override
    public void publish(DomainEvent event) {
        published.add(event);
    }

    public List<DomainEvent> published() {
        return List.copyOf(published);
    }
}
