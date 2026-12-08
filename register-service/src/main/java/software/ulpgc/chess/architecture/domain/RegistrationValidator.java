package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.ports.Clock;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class RegistrationValidator {
    private static final int maxNameLength = 100;
    private static final int maxEmailLength = 254;
    private static final int minPasswordLength = 8;
    private static final int maxAge = 120;
    private static final String usernamePattern = "[A-Za-z0-9_]{3,20}";
    private static final String emailPattern = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+";

    private final Clock clock;
    private final List<Rule> rules = List.of(
            new Rule("Escribe tu nombre (100 caracteres como máximo)", registration -> isName(registration.firstName())),
            new Rule("Escribe tu apellido (100 caracteres como máximo)", registration -> isName(registration.lastName())),
            new Rule("Indica tu fecha de nacimiento", registration -> registration.birthDate().isPresent()),
            new Rule("La fecha de nacimiento no es válida", registration -> isBirthDate(registration.birthDate().orElseThrow())),
            new Rule("El correo electrónico no es válido", registration -> isEmail(registration.email())),
            new Rule("El nombre de usuario debe tener entre 3 y 20 caracteres y solo puede llevar letras sin tilde, números o guion bajo",
                    registration -> registration.username().matches(usernamePattern)),
            new Rule("La contraseña debe tener al menos 8 caracteres", registration -> registration.password().length() >= minPasswordLength),
            new Rule("Elige si quieres ser jugador o espectador", registration -> registration.role().isPresent()));

    public RegistrationValidator(Clock clock) {
        this.clock = clock;
    }

    public Optional<String> firstViolation(Registration registration) {
        for (Rule rule : rules) {
            if (!rule.condition().test(registration)) return Optional.of(rule.reason());
        }
        return Optional.empty();
    }

    private boolean isName(String name) {
        return !name.isBlank() && name.length() <= maxNameLength;
    }

    private boolean isBirthDate(LocalDate birthDate) {
        LocalDate today = LocalDate.ofInstant(clock.now(), ZoneOffset.UTC);
        return birthDate.isBefore(today) && Period.between(birthDate, today).getYears() <= maxAge;
    }

    private boolean isEmail(String email) {
        return email.length() <= maxEmailLength && email.matches(emailPattern);
    }

    private record Rule(String reason, Predicate<Registration> condition) {
    }
}
