package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Account;

public interface AccountSerializer {
    String serialize(Account account);
}
