package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.DatalakeEvent;
import software.ulpgc.chess.architecture.ports.EventReader;
import software.ulpgc.chess.architecture.ports.OffsetStore;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.Projection;

import java.util.List;

public class ProcessDatalakeOperation implements Operation {
    private final EventReader reader;
    private final OffsetStore offsets;
    private final List<Projection> projections;

    public ProcessDatalakeOperation(EventReader reader, OffsetStore offsets, List<Projection> projections) {
        this.reader = reader;
        this.offsets = offsets;
        this.projections = List.copyOf(projections);
    }

    @Override
    public Output execute(Input input) {
        return Output.ok("{\"processedEvents\":" + processPending() + "}");
    }

    public synchronized int processPending() {
        int processed = 0;
        for (String file : reader.files()) {
            processed += process(file);
        }
        return processed;
    }

    private int process(String file) {
        int lastLine = offsets.lastLine(file);
        List<DatalakeEvent> events = reader.readAfter(file, lastLine);
        for (DatalakeEvent event : events) {
            lastLine = processed(file, event, lastLine);
        }
        return events.size();
    }

    private int processed(String file, DatalakeEvent event, int lastLine) {
        applyToEachProjection(event);
        offsets.save(file, lastLine + 1);
        return lastLine + 1;
    }

    private void applyToEachProjection(DatalakeEvent event) {
        for (Projection projection : projections) {
            projection.apply(event);
        }
    }
}
