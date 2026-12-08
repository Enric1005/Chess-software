package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.ports.AccountStore;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;

import java.util.Optional;

public class AccountRegistry {
    private final AccountStore store;
    private final PlayerDirectory players;

    public AccountRegistry(AccountStore store, PlayerDirectory players) {
        this.store = store;
        this.players = players;
    }

    public Optional<Account> find(String id) {
        return store.find(id);
    }

    public boolean isEmailTaken(Registration registration) {
        return store.findByEmail(registration.email()).isPresent();
    }

    public UsernameStatus usernameStatus(Registration registration) {
        if (store.findByUsername(registration.username()).isPresent()) return UsernameStatus.TAKEN;
        return players.statusOf(registration.username());
    }

    public boolean add(Account account) {
        if (!store.add(account)) return false;
        if (account.role() == Role.SPECTATOR || players.create(account.username(), account.id())) return true;
        store.remove(account.id());
        return false;
    }

    public boolean remove(Account account) {
        if (account.role() == Role.PLAYER && !players.unlink(account.username())) return false;
        store.remove(account.id());
        return true;
    }
}
