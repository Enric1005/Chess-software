package software.ulpgc.chess.architecture.ports;

public interface OffsetStore {
    int lastLine(String file);

    void save(String file, int lastLine);
}
