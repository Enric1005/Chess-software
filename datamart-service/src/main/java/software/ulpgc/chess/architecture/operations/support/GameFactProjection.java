package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.model.GameFact;
import software.ulpgc.chess.architecture.ports.GameFactStore;
import software.ulpgc.chess.architecture.ports.Projection;

import java.util.function.UnaryOperator;

public class GameFactProjection implements Projection {
    private final GameFactStore facts;

    public GameFactProjection(GameFactStore facts) {
        this.facts = facts;
    }

    @Override
    public void apply(DatalakeEvent event) {
        switch (event.type()) {
            case "GameCreated" -> facts.save(GameFact.created(event.text("gameId"), event.text("whitePlayerId")));
            case "PlayerJoined" -> update(event, fact -> fact.joinedBy(event.text("blackPlayerId"), event.occurredAt()));
            case "MoveMade" -> update(event, fact -> fact.withMove(moveOf(event)));
            case "GameEnded" -> update(event, fact -> fact.endedWith(event.field("winnerPlayerId"), event.occurredAt()));
            default -> { }
        }
    }

    private void update(DatalakeEvent event, UnaryOperator<GameFact> change) {
        facts.find(event.text("gameId")).map(change).ifPresent(facts::save);
    }

    private String moveOf(DatalakeEvent event) {
        return event.text("from") + event.text("to") + event.field("promotion").orElse("");
    }
}
