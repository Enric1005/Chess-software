package software.ulpgc.tests;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class ArchitectureDependencyTest {
    private static final Path ARCHITECTURE = Path.of("src/main/java/software/ulpgc/chess/architecture");
    private static final List<String> ALLOWED_PREFIXES = List.of("java.", "software.ulpgc.chess.architecture.");

    @Test
    void architectureOnlyDependsOnJdkAndItself() throws IOException {
        assertThat(forbiddenImportsIn(sourceFiles())).isEmpty();
    }

    private List<Path> sourceFiles() throws IOException {
        try (Stream<Path> paths = Files.walk(ARCHITECTURE)) {
            return paths.filter(path -> path.toString().endsWith(".java")).toList();
        }
    }

    private List<String> forbiddenImportsIn(List<Path> files) throws IOException {
        List<String> forbidden = new ArrayList<>();
        for (Path file : files) {
            forbidden.addAll(forbiddenImportsIn(file));
        }
        return forbidden;
    }

    private List<String> forbiddenImportsIn(Path file) throws IOException {
        List<String> forbidden = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            addIfForbidden(forbidden, file, line.strip());
        }
        return forbidden;
    }

    private void addIfForbidden(List<String> forbidden, Path file, String line) {
        if (!line.startsWith("import ")) return;
        String imported = importedName(line);
        if (isAllowed(imported)) return;
        forbidden.add(file.getFileName() + ": " + imported);
    }

    private String importedName(String line) {
        return line.replaceFirst("^import\\s+(static\\s+)?", "").replace(";", "").strip();
    }

    private boolean isAllowed(String imported) {
        for (String prefix : ALLOWED_PREFIXES) {
            if (imported.startsWith(prefix)) return true;
        }
        return false;
    }
}
