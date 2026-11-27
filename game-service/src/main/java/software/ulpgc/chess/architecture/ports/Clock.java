package software.ulpgc.chess.architecture.ports;

import java.time.Instant;

public interface Clock {
    Instant now();
}
