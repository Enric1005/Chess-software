package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.ports.GameFactStore;
import software.ulpgc.chess.architecture.ports.OpeningStatsStore;
import software.ulpgc.chess.architecture.ports.Projection;

public class OpeningStatsProjection implements Projection {
    private final GameFactStore facts;
    private final OpeningStatsStore openings;

    public OpeningStatsProjection(GameFactStore facts, OpeningStatsStore openings) {
        this.facts = facts;
        this.openings = openings;
    }

    @Override
    public void apply(DatalakeEvent event) {
        if (!event.type().equals("GameEnded")) return;
        facts.find(event.text("gameId")).filter(GameFact::wasPlayed).filter(GameFact::hasFullOpening).ifPresent(this::count);
    }

    private void count(GameFact fact) {
        openings.save(openings.openingStatsOf(fact.opening()).withGame(fact.result().orElseThrow()));
    }
}
