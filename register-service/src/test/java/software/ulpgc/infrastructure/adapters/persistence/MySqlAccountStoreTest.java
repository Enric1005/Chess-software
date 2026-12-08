package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.PersonalData;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.ports.AccountStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlAccountStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlAccountStoreTest {
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);
    private final String username = "Test_" + suffix;
    private final String email = suffix + "@example.com";
    private final Account account = accountWith(username, email);
    private AccountStore store;

    @BeforeEach
    void connect() {
        store = new MySqlAccountStore(new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD")))
                .createTableIfMissing();
    }

    @Test
    void addsAnAccountAndFindsItByIdUsernameAndEmail() {
        assertThat(store.add(account)).isTrue();

        assertThat(store.find(account.id())).contains(account);
        assertThat(store.findByUsername(username)).contains(account);
        assertThat(store.findByEmail(email)).contains(account);
    }

    @Test
    void anUnknownAccountIsEmpty() {
        assertThat(store.find(account.id())).isEmpty();
        assertThat(store.findByUsername(username)).isEmpty();
        assertThat(store.findByEmail(email)).isEmpty();
    }

    @Test
    void rejectsAUsernameInUseEvenWithOtherCapitalLetters() {
        store.add(account);

        assertThat(store.add(accountWith(username.toUpperCase(), "other-" + email))).isFalse();
    }

    @Test
    void rejectsAnEmailInUseEvenWithOtherCapitalLetters() {
        store.add(account);

        assertThat(store.add(accountWith("Other_" + suffix, email.toUpperCase()))).isFalse();
    }

    @Test
    void aRemovedAccountFreesItsUsernameAndEmail() {
        store.add(account);

        store.remove(account.id());

        assertThat(store.findByUsername(username)).isEmpty();
        assertThat(store.add(accountWith(username, email))).isTrue();
    }

    private static Account accountWith(String username, String email) {
        PersonalData personalData = new PersonalData("Ana", "Pérez", LocalDate.of(2005, 3, 27), email);
        return new Account(UUID.randomUUID().toString(), personalData, username, "hash", Role.PLAYER);
    }
}
