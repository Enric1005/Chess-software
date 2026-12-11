package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.PlayerStats;

public interface PlayerStatsStore {
    PlayerStats playerStatsOf(String playerId);

    void save(PlayerStats stats);
}
