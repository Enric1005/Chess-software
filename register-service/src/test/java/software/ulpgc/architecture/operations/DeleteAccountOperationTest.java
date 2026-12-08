package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.model.events.AccountDeleted;
import software.ulpgc.chess.architecture.operations.DeleteAccountOperation;
import software.ulpgc.chess.architecture.operations.support.AccountEvents;
import software.ulpgc.chess.architecture.operations.support.AccountRegistry;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class DeleteAccountOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private static final FakeInput account = FakeInput.withPathParam("id", "account-1");
    private static final FakeInput accountByItsOwner = account.andHeader("X-Account-Id", "account-1");
    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final FakePlayerDirectory players = new FakePlayerDirectory(UsernameStatus.TAKEN, true);

    @Test
    void theOwnerDeletesTheAccountAndItsPlayerIsUnlinked() {
        addAccountOf(Role.PLAYER);

        assertThat(delete(accountByItsOwner, players)).isEqualTo(Operation.Output.noContent());
        assertThat(store.find("account-1")).isEmpty();
        assertThat(players.unlinked()).containsExactly("ana");
        assertThat(publisher.published()).containsExactly(new AccountDeleted("account-1", Role.PLAYER, now));
    }

    @Test
    void aSpectatorHasNoPlayerToUnlink() {
        addAccountOf(Role.SPECTATOR);

        assertThat(delete(accountByItsOwner, players)).isEqualTo(Operation.Output.noContent());
        assertThat(players.unlinked()).isEmpty();
        assertThat(publisher.published()).containsExactly(new AccountDeleted("account-1", Role.SPECTATOR, now));
    }

    @Test
    void nobodyElseDeletesTheAccount() {
        addAccountOf(Role.PLAYER);
        Operation.Output forbidden = Operation.Output.forbidden(DeleteAccountOperation.notOwnerReason);

        assertThat(delete(account.andHeader("X-Account-Id", "account-2"), players)).isEqualTo(forbidden);
        assertThat(delete(account, players)).isEqualTo(forbidden);
        assertNothingDeleted();
    }

    @Test
    void anUnknownAccountIsNotFound() {
        assertThat(delete(accountByItsOwner, players)).isEqualTo(Operation.Output.notFound(DeleteAccountOperation.notFoundReason));
        assertThat(publisher.published()).isEmpty();
    }

    @Test
    void keepsTheAccountWhenItsPlayerCannotBeUnlinked() {
        addAccountOf(Role.PLAYER);
        FakePlayerDirectory failing = new FakePlayerDirectory(UsernameStatus.UNKNOWN, false);

        assertThat(delete(accountByItsOwner, failing)).isEqualTo(Operation.Output.unavailable(DeleteAccountOperation.unavailableReason));
        assertNothingDeleted();
    }

    private void addAccountOf(Role role) {
        store.add(Registrations.of(role).toAccount("account-1", "hash"));
    }

    private void assertNothingDeleted() {
        assertThat(store.find("account-1")).isPresent();
        assertThat(publisher.published()).isEmpty();
    }

    private Operation.Output delete(FakeInput input, FakePlayerDirectory directory) {
        return new DeleteAccountOperation(new AccountRegistry(store, directory), new AccountEvents(publisher, () -> now)).execute(input);
    }
}
