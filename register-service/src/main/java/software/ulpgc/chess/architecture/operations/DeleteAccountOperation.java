package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.operations.support.AccountEvents;
import software.ulpgc.chess.architecture.operations.support.AccountRegistry;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class DeleteAccountOperation implements Operation {
    public static final String accountHeader = "X-Account-Id";
    public static final String notOwnerReason = "Solo puedes borrar tu propia cuenta";
    public static final String notFoundReason = "La cuenta no existe";
    public static final String unavailableReason = "No se ha podido borrar la cuenta. Inténtalo de nuevo en unos minutos";
    private final AccountRegistry accounts;
    private final AccountEvents events;

    public DeleteAccountOperation(AccountRegistry accounts, AccountEvents events) {
        this.accounts = accounts;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        String id = input.pathParam("id");
        if (!input.header(accountHeader).equals(Optional.of(id))) return Output.forbidden(notOwnerReason);
        Optional<Account> account = accounts.find(id);
        if (account.isEmpty()) return Output.notFound(notFoundReason);
        return delete(account.get());
    }

    private Output delete(Account account) {
        if (!accounts.remove(account)) return Output.unavailable(unavailableReason);
        events.deleted(account);
        return Output.noContent();
    }
}
