package software.ulpgc.architecture.model;

import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.model.Role;

import java.time.LocalDate;
import java.util.Optional;

public class Registrations {

    public static Registration valid() {
        return of(Role.PLAYER);
    }

    public static Registration of(Role role) {
        return new Registration("Ana", "Pérez", Optional.of(LocalDate.of(2005, 3, 27)), "ana@example.com", "ana", "12345678", Optional.of(role));
    }
}
