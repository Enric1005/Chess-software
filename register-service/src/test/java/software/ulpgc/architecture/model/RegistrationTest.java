package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.PersonalData;
import software.ulpgc.chess.architecture.model.Role;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationTest {

    @Test
    void becomesAnAccountWithTheHashInsteadOfThePassword() {
        PersonalData personalData = new PersonalData("Ana", "Pérez", LocalDate.of(2005, 3, 27), "ana@example.com");

        assertThat(Registrations.valid().toAccount("account-1", "hash"))
                .isEqualTo(new Account("account-1", personalData, "ana", "hash", Role.PLAYER));
    }
}
