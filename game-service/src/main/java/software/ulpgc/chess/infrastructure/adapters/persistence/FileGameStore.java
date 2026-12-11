package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class FileGameStore implements GameStore {
    private static final String extension = ".json";
    private static final String validId = "[A-Za-z0-9-]{9,}";

    private final File root;
    private final GameDeserializer deserializer;

    public FileGameStore(File root, GameDeserializer deserializer) {
        this.root = root;
        this.deserializer = deserializer;
    }

    @Override
    public Optional<String> load(String id) {
        if (!id.matches(validId)) return Optional.empty();
        return unchecked(() -> loadFile(toFile(id).toPath()));
    }

    @Override
    public Optional<String> loadByCode(String code) {
        Optional<String> wanted = Optional.of(code);
        for (String json : loadAll()) {
            if (deserializer.deserialize(json).room().code().equals(wanted)) return Optional.of(json);
        }
        return Optional.empty();
    }

    @Override
    public List<String> loadAll() {
        return unchecked(() -> readAll(gameFiles()));
    }

    @Override
    public List<String> loadIn(GameStatus status) {
        List<String> games = new ArrayList<>();
        for (String json : loadAll()) {
            if (deserializer.deserialize(json).status() == status) games.add(json);
        }
        return games;
    }

    @Override
    public void save(Game game, String json) {
        unchecked(() -> write(toFile(game.id()).toPath(), json));
    }

    private Optional<String> loadFile(Path file) throws IOException {
        if (!Files.exists(file)) return Optional.empty();
        return Optional.of(Files.readString(file));
    }

    private List<String> readAll(List<Path> files) throws IOException {
        List<String> games = new ArrayList<>();
        for (Path file : files) {
            games.add(Files.readString(file));
        }
        return games;
    }

    private List<Path> gameFiles() throws IOException {
        if (!root.exists()) return List.of();
        try (Stream<Path> paths = Files.walk(root.toPath())) {
            return paths.filter(path -> path.toString().endsWith(extension)).toList();
        }
    }

    private Path write(Path file, String game) throws IOException {
        Files.createDirectories(file.getParent());
        return Files.writeString(file, game);
    }

    private File toFile(String id) {
        File current = this.root;
        for (int i = 0; i < 9; i += 3)
            current = new File(current, id.substring(0, i + 3));
        return new File(current, id + extension);
    }

    private static <T> T unchecked(FileAction<T> action) {
        try {
            return action.run();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private interface FileAction<T> {
        T run() throws IOException;
    }
}
