package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;
import software.ulpgc.chess.infrastructure.adapters.JsonMatchDeserializer;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonMatchDeserializerTest {
    private static final String valid = "{\"gameId\":\"game-1\",\"whitePlayerId\":\"white-1\",\"blackPlayerId\":\"black-1\",\"result\":\"WHITE_WINS\",\"endReason\":\"CHECKMATE\",\"endedAt\":\"2026-12-09T11:00:00Z\",\"moves\":[{\"from\":\"e2\",\"to\":\"e4\",\"fenAfter\":\"fen-1\"},{\"from\":\"e7\",\"to\":\"e8\",\"promotion\":\"Q\",\"fenAfter\":\"fen-2\"}]}";
    private final JsonMatchDeserializer deserializer = new JsonMatchDeserializer();

    @Test
    void readsTheMatchAndNumbersItsMoves() {
        assertThat(deserializer.deserialize(valid)).contains(new Match("game-1", "white-1", "black-1", MatchResult.WHITE_WINS,
                EndReason.CHECKMATE, Instant.parse("2026-12-09T11:00:00Z"), List.of(
                new MatchMove(1, "e2", "e4", Optional.empty(), "fen-1"),
                new MatchMove(2, "e7", "e8", Optional.of("Q"), "fen-2"))));
    }

    @Test
    void rejectsWhatIsNotACompleteMatch() {
        List<String> invalid = List.of(
                "",
                "not json",
                valid.replace("\"gameId\":\"game-1\",", ""),
                valid.replace("\"blackPlayerId\":\"black-1\"", "\"blackPlayerId\":\"  \""),
                valid.replace("WHITE_WINS", "SOMEBODY_WINS"),
                valid.replace("CHECKMATE", "BOREDOM"),
                valid.replace("2026-12-09T11:00:00Z", "yesterday"),
                valid.replace("\"to\":\"e4\"", "\"to\":\"z9\""),
                valid.replace("\"promotion\":\"Q\"", "\"promotion\":\"K\""),
                valid.replace(",\"fenAfter\":\"fen-1\"", ""));

        assertThat(invalid).allMatch(body -> deserializer.deserialize(body).isEmpty());
    }
}
