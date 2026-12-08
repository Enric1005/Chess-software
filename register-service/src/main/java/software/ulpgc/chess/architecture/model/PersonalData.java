package software.ulpgc.chess.architecture.model;

import java.time.LocalDate;

public record PersonalData(String firstName, String lastName, LocalDate birthDate, String email) {
}
