package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryMatchStore implements MatchStore {
    private final Map<String, Match> matches = new LinkedHashMap<>();

    @Override
    public boolean add(Match match) {
        return matches.putIfAbsent(match.gameId(), match) == null;
    }

    @Override
    public Optional<Match> find(String gameId) {
        return Optional.ofNullable(matches.get(gameId));
    }

    @Override
    public List<Match> findByPlayer(String playerId) {
        List<Match> played = new ArrayList<>();
        for (Match match : matches.values()) {
            if (match.whitePlayerId().equals(playerId) || match.blackPlayerId().equals(playerId)) played.add(match);
        }
        played.sort(Comparator.comparing(Match::endedAt).reversed());
        return played;
    }
}
