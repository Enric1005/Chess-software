package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.ports.StatsSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonStatsSerializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonStatsSerializerTest {
    private final StatsSerializer serializer = new JsonStatsSerializer();

    @Test
    void writesThePlayerStatsWithTheirPercentageAndAverageDuration() {
        String json = serializer.serialize(new PlayerStats("ana", 4, 3, 1, 0, 400));

        assertThat(json).isEqualTo("{\"playerId\":\"ana\",\"played\":4,\"wins\":3,\"draws\":1,\"losses\":0,\"winPercentage\":75,\"averageDurationSeconds\":100}");
    }

    @Test
    void writesTheOpeningsInTheirOrder() {
        String json = serializer.serialize(List.of(new OpeningStats("e2e4 e7e5", 2, 1, 1, 0), new OpeningStats("d2d4 d7d5", 1, 0, 0, 1)));

        assertThat(json).isEqualTo("[{\"opening\":\"e2e4 e7e5\",\"played\":2,\"whiteWins\":1,\"draws\":1,\"blackWins\":0},"
                + "{\"opening\":\"d2d4 d7d5\",\"played\":1,\"whiteWins\":0,\"draws\":0,\"blackWins\":1}]");
    }

    @Test
    void writesAnEmptyListWhenThereAreNoOpenings() {
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
