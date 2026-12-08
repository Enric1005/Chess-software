package software.ulpgc.chess.architecture.model;

public record Credentials(String login, String password) {

    public boolean usesEmail() {
        return login.contains("@");
    }
}
