package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.chess.architecture.domain.RegistrationValidator;
import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.model.Role;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationValidatorTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private static final String firstNameReason = "Escribe tu nombre (100 caracteres como máximo)";
    private static final String lastNameReason = "Escribe tu apellido (100 caracteres como máximo)";
    private static final String missingBirthDateReason = "Indica tu fecha de nacimiento";
    private static final String birthDateReason = "La fecha de nacimiento no es válida";
    private static final String emailReason = "El correo electrónico no es válido";
    private static final String usernameReason = "El nombre de usuario debe tener entre 3 y 20 caracteres y solo puede llevar letras sin tilde, números o guion bajo";
    private static final String passwordReason = "La contraseña debe tener al menos 8 caracteres";
    private static final String roleReason = "Elige si quieres ser jugador o espectador";
    private final RegistrationValidator validator = new RegistrationValidator(() -> now);
    private final Registration valid = Registrations.valid();

    @Test
    void acceptsAValidRegistration() {
        assertThat(validator.firstViolation(valid)).isEmpty();
        assertThat(validator.firstViolation(Registrations.of(Role.SPECTATOR))).isEmpty();
    }

    @Test
    void requiresAFirstNameOfAtMostOneHundredCharacters() {
        assertThat(validator.firstViolation(withNames("", "Pérez"))).contains(firstNameReason);
        assertThat(validator.firstViolation(withNames("a".repeat(101), "Pérez"))).contains(firstNameReason);
        assertThat(validator.firstViolation(withNames("a".repeat(100), "Pérez"))).isEmpty();
    }

    @Test
    void requiresALastNameOfAtMostOneHundredCharacters() {
        assertThat(validator.firstViolation(withNames("Ana", " "))).contains(lastNameReason);
        assertThat(validator.firstViolation(withNames("Ana", "a".repeat(101)))).contains(lastNameReason);
    }

    @Test
    void requiresABirthDateInThePast() {
        assertThat(validator.firstViolation(withBirthDate(Optional.empty()))).contains(missingBirthDateReason);
        assertThat(validator.firstViolation(bornOn("2026-12-08"))).contains(birthDateReason);
        assertThat(validator.firstViolation(bornOn("2027-01-01"))).contains(birthDateReason);
        assertThat(validator.firstViolation(bornOn("2026-12-07"))).isEmpty();
    }

    @Test
    void acceptsAtMostOneHundredAndTwentyYears() {
        assertThat(validator.firstViolation(bornOn("1905-12-09"))).isEmpty();
        assertThat(validator.firstViolation(bornOn("1905-12-08"))).contains(birthDateReason);
    }

    @Test
    void requiresAnEmailWithBasicFormat() {
        assertThat(validator.firstViolation(withEmail(""))).contains(emailReason);
        assertThat(validator.firstViolation(withEmail("ana"))).contains(emailReason);
        assertThat(validator.firstViolation(withEmail("ana@example"))).contains(emailReason);
        assertThat(validator.firstViolation(withEmail("ana perez@example.com"))).contains(emailReason);
        assertThat(validator.firstViolation(withEmail("a".repeat(250) + "@b.es"))).contains(emailReason);
    }

    @Test
    void requiresAUsernameWithValidCharactersAndLength() {
        assertThat(validator.firstViolation(withCredentials("an", "12345678"))).contains(usernameReason);
        assertThat(validator.firstViolation(withCredentials("a".repeat(21), "12345678"))).contains(usernameReason);
        assertThat(validator.firstViolation(withCredentials("josé", "12345678"))).contains(usernameReason);
        assertThat(validator.firstViolation(withCredentials("Ana_2005", "12345678"))).isEmpty();
    }

    @Test
    void requiresAPasswordOfAtLeastEightCharacters() {
        assertThat(validator.firstViolation(withCredentials("ana", "1234567"))).contains(passwordReason);
    }

    @Test
    void requiresARole() {
        Registration withoutRole = new Registration(valid.firstName(), valid.lastName(), valid.birthDate(), valid.email(), valid.username(), valid.password(), Optional.empty());

        assertThat(validator.firstViolation(withoutRole)).contains(roleReason);
    }

    private Registration withNames(String firstName, String lastName) {
        return new Registration(firstName, lastName, valid.birthDate(), valid.email(), valid.username(), valid.password(), valid.role());
    }

    private Registration bornOn(String date) {
        return withBirthDate(Optional.of(LocalDate.parse(date)));
    }

    private Registration withBirthDate(Optional<LocalDate> birthDate) {
        return new Registration(valid.firstName(), valid.lastName(), birthDate, valid.email(), valid.username(), valid.password(), valid.role());
    }

    private Registration withEmail(String email) {
        return new Registration(valid.firstName(), valid.lastName(), valid.birthDate(), email, valid.username(), valid.password(), valid.role());
    }

    private Registration withCredentials(String username, String password) {
        return new Registration(valid.firstName(), valid.lastName(), valid.birthDate(), valid.email(), username, password, valid.role());
    }
}
