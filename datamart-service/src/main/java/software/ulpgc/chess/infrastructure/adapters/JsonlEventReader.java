package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.ports.EventReader;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class JsonlEventReader implements EventReader {
    private static final String extension = ".jsonl";
    private static final int serviceAndFileDepth = 2;

    private final Path root;

    public JsonlEventReader(Path root) {
        this.root = root;
    }

    @Override
    public List<String> files() {
        if (Files.notExists(root)) return List.of();
        try {
            return sortedByDayThenService(eventFiles());
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    @Override
    public List<DatalakeEvent> readAfter(String file, int processedLines) {
        try {
            return eventsOf(completeLines(Files.readString(root.resolve(file), StandardCharsets.UTF_8)), processedLines);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private List<String> eventFiles() throws IOException {
        try (Stream<Path> paths = Files.walk(root, serviceAndFileDepth)) {
            return paths.filter(path -> path.toString().endsWith(extension)).map(this::nameOf).toList();
        }
    }

    private String nameOf(Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private List<String> sortedByDayThenService(List<String> files) {
        List<String> sorted = new ArrayList<>(files);
        sorted.sort(Comparator.comparing(this::dayOf).thenComparing(this::serviceOf));
        return sorted;
    }

    private String dayOf(String file) {
        return file.substring(file.indexOf('/') + 1);
    }

    private String serviceOf(String file) {
        return file.substring(0, file.indexOf('/'));
    }

    private List<String> completeLines(String content) {
        int lastLineEnd = content.lastIndexOf('\n');
        if (lastLineEnd < 0) return List.of();
        return content.substring(0, lastLineEnd).lines().toList();
    }

    private List<DatalakeEvent> eventsOf(List<String> lines, int processedLines) {
        List<DatalakeEvent> events = new ArrayList<>();
        for (String line : lines.subList(Math.min(processedLines, lines.size()), lines.size())) {
            events.add(eventOf(JsonParser.parseString(line).getAsJsonObject()));
        }
        return events;
    }

    private DatalakeEvent eventOf(JsonObject line) {
        return new DatalakeEvent(
                line.get("type").getAsString(),
                Instant.parse(line.get("occurredAt").getAsString()),
                dataOf(line.getAsJsonObject("data")));
    }

    private Map<String, String> dataOf(JsonObject data) {
        Map<String, String> fields = new HashMap<>();
        for (Map.Entry<String, JsonElement> field : data.entrySet()) {
            fields.put(field.getKey(), field.getValue().getAsString());
        }
        return fields;
    }
}
