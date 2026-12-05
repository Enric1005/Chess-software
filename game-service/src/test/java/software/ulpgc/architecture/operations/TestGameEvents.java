package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;
import software.ulpgc.chess.architecture.ports.MatchArchive;
import software.ulpgc.chess.infrastructure.adapters.DatalakeListener;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.MatchArchiveListener;

import java.util.List;

public final class TestGameEvents {

    private TestGameEvents() {
    }

    public static GameEvents recordingInto(EventPublisher events, MatchArchive archive, Clock clock) {
        return new GameEvents(List.of(new MatchArchiveListener(archive), new DatalakeListener(events)), clock, new FenPositionSerializer());
    }
}
