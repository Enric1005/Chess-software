package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Account;

import java.util.Optional;

public interface AccountStore {
    Optional<Account> find(String id);

    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    boolean add(Account account);

    void remove(String id);
}
