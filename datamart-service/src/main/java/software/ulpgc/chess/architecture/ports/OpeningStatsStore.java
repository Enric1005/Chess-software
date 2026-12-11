package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.OpeningStats;

import java.util.List;

public interface OpeningStatsStore {
    OpeningStats openingStatsOf(String opening);

    void save(OpeningStats stats);

    List<OpeningStats> mostPlayed(int limit);
}
