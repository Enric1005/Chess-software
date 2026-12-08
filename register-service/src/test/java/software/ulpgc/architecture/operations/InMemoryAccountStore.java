package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.ports.AccountStore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryAccountStore implements AccountStore {
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public Optional<Account> find(String id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public Optional<Account> findByUsername(String username) {
        for (Account account : accounts.values()) {
            if (account.username().equalsIgnoreCase(username)) return Optional.of(account);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        for (Account account : accounts.values()) {
            if (account.personalData().email().equalsIgnoreCase(email)) return Optional.of(account);
        }
        return Optional.empty();
    }

    @Override
    public boolean add(Account account) {
        if (findByUsername(account.username()).isPresent() || findByEmail(account.personalData().email()).isPresent()) return false;
        accounts.put(account.id(), account);
        return true;
    }

    @Override
    public void remove(String id) {
        accounts.remove(id);
    }
}
