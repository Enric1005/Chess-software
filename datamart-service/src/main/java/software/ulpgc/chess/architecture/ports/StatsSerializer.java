package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.model.PlayerStats;

import java.util.List;

public interface StatsSerializer {
    String serialize(PlayerStats stats);

    String serialize(List<OpeningStats> openings);
}
