package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.DatalakeEvent;

import java.util.List;

public interface EventReader {
    List<String> files();

    List<DatalakeEvent> readAfter(String file, int processedLines);
}
