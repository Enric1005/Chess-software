package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.OpeningStatsStore;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.StatsSerializer;

public class ListOpeningStatsOperation implements Operation {
    public static final int shownOpenings = 10;

    private final ProcessDatalakeOperation processing;
    private final OpeningStatsStore openings;
    private final StatsSerializer serializer;

    public ListOpeningStatsOperation(ProcessDatalakeOperation processing, OpeningStatsStore openings, StatsSerializer serializer) {
        this.processing = processing;
        this.openings = openings;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        processing.processPending();
        return Output.ok(serializer.serialize(openings.mostPlayed(shownOpenings)));
    }
}
