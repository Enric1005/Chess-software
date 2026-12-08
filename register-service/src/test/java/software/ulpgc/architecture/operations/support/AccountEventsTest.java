package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.architecture.operations.RecordingEventPublisher;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.events.AccountCreated;
import software.ulpgc.chess.architecture.model.events.AccountDeleted;
import software.ulpgc.chess.architecture.operations.support.AccountEvents;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AccountEventsTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();

    @Test
    void publishesOnlyTheIdAndTheRole() {
        new AccountEvents(publisher, () -> now).created(Registrations.of(Role.SPECTATOR).toAccount("account-1", "hash"));

        assertThat(publisher.published()).containsExactly(new AccountCreated("account-1", Role.SPECTATOR, now));
    }

    @Test
    void publishesADeletedAccount() {
        new AccountEvents(publisher, () -> now).deleted(Registrations.of(Role.PLAYER).toAccount("account-1", "hash"));

        assertThat(publisher.published()).containsExactly(new AccountDeleted("account-1", Role.PLAYER, now));
    }
}
