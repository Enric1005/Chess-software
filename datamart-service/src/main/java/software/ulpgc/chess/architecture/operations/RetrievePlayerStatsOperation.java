package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerStatsStore;
import software.ulpgc.chess.architecture.ports.StatsSerializer;

public class RetrievePlayerStatsOperation implements Operation {
    private final ProcessDatalakeOperation processing;
    private final PlayerStatsStore stats;
    private final StatsSerializer serializer;

    public RetrievePlayerStatsOperation(ProcessDatalakeOperation processing, PlayerStatsStore stats, StatsSerializer serializer) {
        this.processing = processing;
        this.stats = stats;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        processing.processPending();
        return Output.ok(serializer.serialize(stats.playerStatsOf(input.pathParam("id"))));
    }
}
