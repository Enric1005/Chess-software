package software.ulpgc.infrastructure.adapters.persistence;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.architecture.operations.GameJson;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.MatchArchive;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileMatchArchive;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class FileMatchArchiveTest {
    private static final Instant now = Instant.parse("2026-11-28T12:00:00Z");

    @TempDir
    Path root;

    @Test
    void writesTheFinishedGameAsJsonNamedByItsId() throws IOException {
        MatchArchive archive = new FileMatchArchive(root.resolve("matches"), GameJson.serializer());
        Game finished = Game.waiting("game-1", "white-1").joinedBy("black-1", now).endedAs(GameStatus.RESIGNED);

        archive.archive(finished, Optional.of("black-1"));

        String json = Files.readString(root.resolve("matches").resolve("game-1.json"));
        assertThat(GameJson.deserializer().deserialize(json)).isEqualTo(finished);
    }
}
