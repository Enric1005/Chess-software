package software.ulpgc.chess.architecture.model;

public record Account(String id, PersonalData personalData, String username, String passwordHash, Role role) {
}
