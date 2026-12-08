package software.ulpgc.chess.architecture.domain;

public class UsernameFormat {
    public static final String reason = "El nombre de usuario debe tener entre 3 y 20 caracteres y solo puede llevar letras sin tilde, números o guion bajo";
    private static final String pattern = "[A-Za-z0-9_]{3,20}";

    public static boolean accepts(String username) {
        return username.matches(pattern);
    }
}
