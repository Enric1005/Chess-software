package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;

import java.util.LinkedHashMap;
import java.util.Map;

public class FakePlayerDirectory implements PlayerDirectory {
    private final Map<String, String> accountsByUsername = new LinkedHashMap<>();
    private final UsernameStatus status;
    private final boolean creates;

    public FakePlayerDirectory(UsernameStatus status, boolean creates) {
        this.status = status;
        this.creates = creates;
    }

    @Override
    public UsernameStatus statusOf(String username) {
        return status;
    }

    @Override
    public boolean create(String username, String accountId) {
        if (creates) accountsByUsername.put(username, accountId);
        return creates;
    }

    public Map<String, String> created() {
        return Map.copyOf(accountsByUsername);
    }
}
