package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.events.MatchArchived;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.MatchDeserializer;
import software.ulpgc.chess.architecture.ports.MatchSerializer;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Optional;

public class ArchiveMatchOperation implements Operation {
    public static final String invalidMatchReason = "Faltan datos para guardar la partida";
    private final MatchStore store;
    private final MatchDeserializer deserializer;
    private final MatchSerializer serializer;
    private final EventPublisher publisher;
    private final Clock clock;

    public ArchiveMatchOperation(MatchStore store, MatchDeserializer deserializer, MatchSerializer serializer,
                                 EventPublisher publisher, Clock clock) {
        this.store = store;
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<Match> match = deserializer.deserialize(input.body());
        if (match.isEmpty()) return Output.badRequest(invalidMatchReason);
        if (!store.add(match.get())) return Output.ok(serializer.serialize(store.find(match.get().gameId()).orElseThrow()));
        publisher.publish(archivedEventOf(match.get()));
        return Output.created(serializer.serialize(match.get()));
    }

    private MatchArchived archivedEventOf(Match match) {
        return new MatchArchived(match.gameId(), match.whitePlayerId(), match.blackPlayerId(), match.result(),
                match.endReason(), match.moves().size(), clock.now());
    }
}
