package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.ports.StatsSerializer;

import java.util.List;

public class PlainStatsSerializer implements StatsSerializer {

    @Override
    public String serialize(PlayerStats stats) {
        return stats.toString();
    }

    @Override
    public String serialize(List<OpeningStats> openings) {
        return openings.toString();
    }
}
