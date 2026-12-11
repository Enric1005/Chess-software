package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.ports.GameFactStore;
import software.ulpgc.chess.architecture.ports.OpeningStatsStore;
import software.ulpgc.chess.architecture.ports.PlayerStatsStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryDatamart implements GameFactStore, PlayerStatsStore, OpeningStatsStore {
    private final Map<String, GameFact> facts = new HashMap<>();
    private final Map<String, PlayerStats> players = new HashMap<>();
    private final Map<String, OpeningStats> openings = new HashMap<>();

    @Override
    public Optional<GameFact> find(String gameId) {
        return Optional.ofNullable(facts.get(gameId));
    }

    @Override
    public void save(GameFact fact) {
        facts.put(fact.gameId(), fact);
    }

    @Override
    public PlayerStats playerStatsOf(String playerId) {
        return players.getOrDefault(playerId, PlayerStats.empty(playerId));
    }

    @Override
    public void save(PlayerStats stats) {
        players.put(stats.playerId(), stats);
    }

    @Override
    public OpeningStats openingStatsOf(String opening) {
        return openings.getOrDefault(opening, OpeningStats.empty(opening));
    }

    @Override
    public void save(OpeningStats stats) {
        openings.put(stats.opening(), stats);
    }

    @Override
    public List<OpeningStats> mostPlayed(int limit) {
        List<OpeningStats> sorted = new ArrayList<>(openings.values());
        sorted.sort(Comparator.comparingInt(OpeningStats::played).reversed().thenComparing(OpeningStats::opening));
        return List.copyOf(sorted.subList(0, Math.min(limit, sorted.size())));
    }
}
