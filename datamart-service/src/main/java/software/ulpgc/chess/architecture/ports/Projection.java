package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.DatalakeEvent;

public interface Projection {
    void apply(DatalakeEvent event);
}
