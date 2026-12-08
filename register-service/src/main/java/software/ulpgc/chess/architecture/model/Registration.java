package software.ulpgc.chess.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Registration(String firstName, String lastName, Optional<LocalDate> birthDate, String email,
                           String username, String password, Optional<Role> role) {

    public Account toAccount(String id, String passwordHash) {
        PersonalData personalData = new PersonalData(firstName, lastName, birthDate.orElseThrow(), email);
        return new Account(id, personalData, username, passwordHash, role.orElseThrow());
    }
}
