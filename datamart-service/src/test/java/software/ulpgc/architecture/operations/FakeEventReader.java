package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.ports.EventReader;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FakeEventReader implements EventReader {
    private final Map<String, List<DatalakeEvent>> files = new LinkedHashMap<>();

    public FakeEventReader append(String file, DatalakeEvent... events) {
        files.computeIfAbsent(file, name -> new ArrayList<>()).addAll(List.of(events));
        return this;
    }

    @Override
    public List<String> files() {
        return List.copyOf(files.keySet());
    }

    @Override
    public List<DatalakeEvent> readAfter(String file, int processedLines) {
        List<DatalakeEvent> events = files.get(file);
        return List.copyOf(events.subList(processedLines, events.size()));
    }
}
