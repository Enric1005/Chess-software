package software.ulpgc.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.architecture.operations.RecordingEventPublisher;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.MatchResult;
import software.ulpgc.chess.architecture.model.events.MatchArchived;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventPublisher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class JsonlEventPublisherTest {
    private static final Instant firstDay = Instant.parse("2026-11-24T10:15:30Z");
    private static final Instant secondDay = Instant.parse("2026-11-25T00:00:01Z");
    private static final int eventsPerThread = 200;

    @TempDir
    Path root;

    private final AtomicReference<Instant> now = new AtomicReference<>(firstDay);

    @Test
    void createsTheFileOfTheDayWithOneJsonLinePerEvent() throws IOException {
        publisher().publish(archived("player-1", firstDay));

        List<String> lines = Files.readAllLines(fileOf("2026-11-24"));

        assertThat(lines).hasSize(1);
        JsonObject line = JsonParser.parseString(lines.get(0)).getAsJsonObject();
        assertThat(line.get("type").getAsString()).isEqualTo("MatchArchived");
        assertThat(line.get("occurredAt").getAsString()).isEqualTo("2026-11-24T10:15:30Z");
        assertThat(line.get("service").getAsString()).isEqualTo("match");
        assertThat(line.getAsJsonObject("data").get("gameId").getAsString()).isEqualTo("player-1");
        assertThat(line.getAsJsonObject("data").has("occurredAt")).isFalse();
    }

    @Test
    void appendsWithoutOverwritingPreviousEvents() throws IOException {
        EventPublisher publisher = publisher();

        publisher.publish(archived("player-1", firstDay));
        publisher.publish(archived("player-2", firstDay));
        publisher().publish(archived("player-3", firstDay));

        assertThat(Files.readAllLines(fileOf("2026-11-24"))).hasSize(3);
    }

    @Test
    void switchesFileWhenTheDayOfTheClockChanges() throws IOException {
        EventPublisher publisher = publisher();

        publisher.publish(archived("player-1", firstDay));
        now.set(secondDay);
        publisher.publish(archived("player-2", secondDay));

        assertThat(Files.readAllLines(fileOf("2026-11-24"))).hasSize(1);
        assertThat(Files.readAllLines(fileOf("2026-11-25"))).hasSize(1);
    }

    @Test
    void concurrentWritesNeverMixLines() throws Exception {
        EventPublisher publisher = publisher();
        Thread first = new Thread(() -> publishMany(publisher, "first"));
        Thread second = new Thread(() -> publishMany(publisher, "second"));

        first.start();
        second.start();
        first.join();
        second.join();

        List<String> lines = Files.readAllLines(fileOf("2026-11-24"));
        assertThat(lines).hasSize(2 * eventsPerThread);
        assertThat(invalidJsonLines(lines)).isEmpty();
    }

    @Test
    void failingToWriteDoesNotThrow() throws IOException {
        Path blockingFile = root.resolve("blocked");
        Files.writeString(blockingFile, "not a folder");

        new JsonlEventPublisher(blockingFile, "match", now::get).publish(archived("player-1", firstDay));

        assertThat(Files.readString(blockingFile)).isEqualTo("not a folder");
    }

    @Test
    void recordingDoubleKeepsThePublishedEventsInOrder() {
        RecordingEventPublisher recording = new RecordingEventPublisher();

        recording.publish(archived("player-1", firstDay));
        recording.publish(archived("player-2", firstDay));

        assertThat(recording.published()).containsExactly(archived("player-1", firstDay), archived("player-2", firstDay));
    }

    private EventPublisher publisher() {
        return new JsonlEventPublisher(root, "match", now::get);
    }

    private Path fileOf(String day) {
        return root.resolve("match").resolve(day + ".jsonl");
    }

    private static MatchArchived archived(String gameId, Instant occurredAt) {
        return new MatchArchived(gameId, "white-1", "black-1", MatchResult.WHITE_WINS, EndReason.CHECKMATE, 20, occurredAt);
    }

    private static void publishMany(EventPublisher publisher, String prefix) {
        for (int index = 0; index < eventsPerThread; index++) {
            publisher.publish(archived(prefix + "-" + index, firstDay));
        }
    }

    private static List<String> invalidJsonLines(List<String> lines) {
        List<String> invalid = new ArrayList<>();
        for (String line : lines) {
            if (!isJsonObject(line)) invalid.add(line);
        }
        return invalid;
    }

    private static boolean isJsonObject(String line) {
        try {
            return JsonParser.parseString(line).isJsonObject();
        } catch (RuntimeException exception) {
            return false;
        }
    }
}
