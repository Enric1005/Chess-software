package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.events.AccountCreated;
import software.ulpgc.chess.architecture.model.events.AccountDeleted;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;

public class AccountEvents {
    private final EventPublisher publisher;
    private final Clock clock;

    public AccountEvents(EventPublisher publisher, Clock clock) {
        this.publisher = publisher;
        this.clock = clock;
    }

    public void created(Account account) {
        publisher.publish(new AccountCreated(account.id(), account.role(), clock.now()));
    }

    public void deleted(Account account) {
        publisher.publish(new AccountDeleted(account.id(), account.role(), clock.now()));
    }
}
