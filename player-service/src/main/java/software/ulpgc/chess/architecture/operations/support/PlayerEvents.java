package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.model.events.GuestCreated;
import software.ulpgc.chess.architecture.model.events.PlayerCreated;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;

public class PlayerEvents {
    private final EventPublisher publisher;
    private final Clock clock;

    public PlayerEvents(EventPublisher publisher, Clock clock) {
        this.publisher = publisher;
        this.clock = clock;
    }

    public void created(Player player) {
        publisher.publish(creationOf(player));
    }

    private DomainEvent creationOf(Player player) {
        if (player.accountId().isEmpty()) return new GuestCreated(player.id(), clock.now());
        return new PlayerCreated(player.id(), player.accountId().get(), clock.now());
    }
}
