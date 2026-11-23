package software.ulpgc.architecure.ports;

public interface SessionHandler {
    boolean checkUser(String usesrname, String password);
}
