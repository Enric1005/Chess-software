package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.ports.GameFactStore;
import software.ulpgc.chess.architecture.ports.PlayerStatsStore;
import software.ulpgc.chess.architecture.ports.Projection;

public class PlayerStatsProjection implements Projection {
    private final GameFactStore facts;
    private final PlayerStatsStore stats;

    public PlayerStatsProjection(GameFactStore facts, PlayerStatsStore stats) {
        this.facts = facts;
        this.stats = stats;
    }

    @Override
    public void apply(DatalakeEvent event) {
        if (!event.type().equals("GameEnded")) return;
        facts.find(event.text("gameId")).filter(GameFact::wasPlayed).ifPresent(this::count);
    }

    private void count(GameFact fact) {
        for (String player : fact.players()) {
            stats.save(stats.playerStatsOf(player).withGame(fact.outcomeFor(player), fact.durationSeconds()));
        }
    }
}
