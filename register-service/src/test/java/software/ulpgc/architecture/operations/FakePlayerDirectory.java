package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.ports.PlayerDirectory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FakePlayerDirectory implements PlayerDirectory {
    private final Map<String, String> accountsByUsername = new LinkedHashMap<>();
    private final List<String> unlinkedUsernames = new ArrayList<>();
    private final UsernameStatus status;
    private final boolean accepts;

    public FakePlayerDirectory(UsernameStatus status, boolean accepts) {
        this.status = status;
        this.accepts = accepts;
    }

    @Override
    public UsernameStatus statusOf(String username) {
        return status;
    }

    @Override
    public boolean create(String username, String accountId) {
        if (accepts) accountsByUsername.put(username, accountId);
        return accepts;
    }

    @Override
    public boolean unlink(String username) {
        if (accepts) unlinkedUsernames.add(username);
        return accepts;
    }

    public Map<String, String> created() {
        return Map.copyOf(accountsByUsername);
    }

    public List<String> unlinked() {
        return List.copyOf(unlinkedUsernames);
    }
}
