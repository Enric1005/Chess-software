package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.architecture.operations.FakePlayerDirectory;
import software.ulpgc.architecture.operations.InMemoryAccountStore;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.operations.support.AccountRegistry;

import static org.assertj.core.api.Assertions.assertThat;

class AccountRegistryTest {
    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final Account player = Registrations.of(Role.PLAYER).toAccount("account-1", "hash");

    @Test
    void theUsernameOfAnAccountIsTakenWithoutAskingForPlayers() {
        store.add(player);

        assertThat(registryWith(UsernameStatus.UNKNOWN, true).usernameStatus(Registrations.valid())).isEqualTo(UsernameStatus.TAKEN);
    }

    @Test
    void otherUsernamesDependOnThePlayers() {
        assertThat(registryWith(UsernameStatus.TAKEN, true).usernameStatus(Registrations.valid())).isEqualTo(UsernameStatus.TAKEN);
        assertThat(registryWith(UsernameStatus.AVAILABLE, true).usernameStatus(Registrations.valid())).isEqualTo(UsernameStatus.AVAILABLE);
    }

    @Test
    void removesTheAccountWhenItsPlayerCannotBeCreated() {
        assertThat(registryWith(UsernameStatus.AVAILABLE, false).add(player)).isFalse();
        assertThat(store.findByUsername("ana")).isEmpty();
    }

    @Test
    void anAccountAddedMeanwhileIsKept() {
        store.add(player);
        Account repeated = Registrations.valid().toAccount("account-2", "other");

        assertThat(registryWith(UsernameStatus.AVAILABLE, true).add(repeated)).isFalse();
        assertThat(store.findByUsername("ana")).contains(player);
    }

    @Test
    void removesAnAccountOnlyAfterUnlinkingItsPlayer() {
        store.add(player);

        assertThat(registryWith(UsernameStatus.UNKNOWN, false).remove(player)).isFalse();
        assertThat(store.find("account-1")).contains(player);
        assertThat(registryWith(UsernameStatus.TAKEN, true).remove(player)).isTrue();
        assertThat(store.find("account-1")).isEmpty();
    }

    private AccountRegistry registryWith(UsernameStatus status, boolean creates) {
        return new AccountRegistry(store, new FakePlayerDirectory(status, creates));
    }
}
