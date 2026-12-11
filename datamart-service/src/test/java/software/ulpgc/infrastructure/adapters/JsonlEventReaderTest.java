package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.ports.EventReader;
import software.ulpgc.chess.infrastructure.adapters.JsonlEventReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JsonlEventReaderTest {
    private static final String gameCreated =
            "{\"type\":\"GameCreated\",\"occurredAt\":\"2026-12-11T10:00:00Z\",\"service\":\"game\",\"data\":{\"gameId\":\"g1\",\"whitePlayerId\":\"ana\"}}\n";
    private static final String playerJoined =
            "{\"type\":\"PlayerJoined\",\"occurredAt\":\"2026-12-11T10:01:00Z\",\"service\":\"game\",\"data\":{\"gameId\":\"g1\",\"blackPlayerId\":\"luis\"}}\n";
    private static final String gameEnded =
            "{\"type\":\"GameEnded\",\"occurredAt\":\"2026-12-11T10:30:00Z\",\"service\":\"game\",\"data\":{\"gameId\":\"g1\",\"status\":\"DRAW\"}}\n";

    @TempDir
    Path root;

    @Test
    void readsEveryEventFromTheBeginningInLineOrder() throws IOException {
        write("game/2026-12-11.jsonl", gameCreated + playerJoined);

        assertThat(reader().readAfter("game/2026-12-11.jsonl", 0)).containsExactly(
                new DatalakeEvent("GameCreated", Instant.parse("2026-12-11T10:00:00Z"), Map.of("gameId", "g1", "whitePlayerId", "ana")),
                new DatalakeEvent("PlayerJoined", Instant.parse("2026-12-11T10:01:00Z"), Map.of("gameId", "g1", "blackPlayerId", "luis")));
    }

    @Test
    void resumesAfterTheLinesAlreadyProcessed() throws IOException {
        write("game/2026-12-11.jsonl", gameCreated + playerJoined + gameEnded);

        List<DatalakeEvent> events = reader().readAfter("game/2026-12-11.jsonl", 2);

        assertThat(events).extracting(DatalakeEvent::type).containsExactly("GameEnded");
    }

    @Test
    void givesNothingWhenEveryLineWasAlreadyProcessed() throws IOException {
        write("game/2026-12-11.jsonl", gameCreated);

        assertThat(reader().readAfter("game/2026-12-11.jsonl", 1)).isEmpty();
    }

    @Test
    void ignoresALastLineThatIsStillBeingWritten() throws IOException {
        write("game/2026-12-11.jsonl", gameCreated + playerJoined.substring(0, 40));

        assertThat(reader().readAfter("game/2026-12-11.jsonl", 0)).extracting(DatalakeEvent::type).containsExactly("GameCreated");
    }

    @Test
    void readsNumericFieldsAsText() throws IOException {
        write("match/2026-12-11.jsonl",
                "{\"type\":\"MatchArchived\",\"occurredAt\":\"2026-12-11T10:30:00Z\",\"service\":\"match\",\"data\":{\"gameId\":\"g1\",\"moveCount\":32}}\n");

        assertThat(reader().readAfter("match/2026-12-11.jsonl", 0).getFirst().field("moveCount")).contains("32");
    }

    @Test
    void listsTheEventFilesByDayAndThenByService() throws IOException {
        write("game/2026-12-11.jsonl", gameCreated);
        write("auth/2026-12-11.jsonl", gameCreated);
        write("register/2026-12-10.jsonl", gameCreated);
        write("game/.gitkeep", "");

        assertThat(reader().files()).containsExactly("register/2026-12-10.jsonl", "auth/2026-12-11.jsonl", "game/2026-12-11.jsonl");
    }

    @Test
    void listsNoFilesWhenTheDatalakeDoesNotExist() {
        EventReader reader = new JsonlEventReader(root.resolve("missing"));

        assertThat(reader.files()).isEmpty();
    }

    private EventReader reader() {
        return new JsonlEventReader(root);
    }

    private void write(String file, String content) throws IOException {
        Path path = root.resolve(file);
        Files.createDirectories(path.getParent());
        Files.writeString(path, content);
    }
}
