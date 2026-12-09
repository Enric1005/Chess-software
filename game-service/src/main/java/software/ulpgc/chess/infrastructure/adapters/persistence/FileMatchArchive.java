package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.MatchArchive;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class FileMatchArchive implements MatchArchive {
    private static final String extension = ".json";

    private final Path root;
    private final GameSerializer serializer;

    public FileMatchArchive(Path root, GameSerializer serializer) {
        this.root = root;
        this.serializer = serializer;
    }

    @Override
    public void archive(Game game, Optional<String> winnerPlayerId) {
        try {
            write(root.resolve(game.id() + extension), serializer.serialize(game));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void write(Path file, String json) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }
}
