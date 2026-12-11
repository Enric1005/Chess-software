package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.OpeningStats;

public interface OpeningStatsStore {
    OpeningStats openingStatsOf(String opening);

    void save(OpeningStats stats);
}
