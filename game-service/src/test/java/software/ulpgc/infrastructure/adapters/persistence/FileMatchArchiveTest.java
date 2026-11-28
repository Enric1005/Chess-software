package software.ulpgc.infrastructure.adapters.persistence;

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

import static org.assertj.core.api.Assertions.assertThat;

class FileMatchArchiveTest {
    @TempDir
    Path root;

    @Test
    void writesTheFinishedGameAsJsonNamedByItsId() throws IOException {
        MatchArchive archive = new FileMatchArchive(root.resolve("matches"), GameJson.serializer());
        Game finished = Game.waiting("game-1", "white-1").joinedBy("black-1").endedAs(GameStatus.RESIGNED);

        archive.archive(finished);

        String json = Files.readString(root.resolve("matches").resolve("game-1.json"));
        assertThat(GameJson.deserializer().deserialize(json)).isEqualTo(finished);
    }
}
