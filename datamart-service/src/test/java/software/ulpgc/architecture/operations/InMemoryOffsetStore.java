package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.OffsetStore;

import java.util.HashMap;
import java.util.Map;

public class InMemoryOffsetStore implements OffsetStore {
    private final Map<String, Integer> lastLines = new HashMap<>();

    @Override
    public int lastLine(String file) {
        return lastLines.getOrDefault(file, 0);
    }

    @Override
    public void save(String file, int lastLine) {
        lastLines.put(file, lastLine);
    }
}
