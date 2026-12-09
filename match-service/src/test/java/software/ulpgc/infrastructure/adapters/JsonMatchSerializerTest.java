package software.ulpgc.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;
import software.ulpgc.chess.infrastructure.adapters.JsonMatchSerializer;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonMatchSerializerTest {
    private static final Match match = new Match("game-1", "white-1", "black-1", MatchResult.DRAW, EndReason.STALEMATE,
            Instant.parse("2026-12-09T11:00:00Z"), List.of(
            new MatchMove(1, "e2", "e4", Optional.empty(), "fen-1"),
            new MatchMove(2, "e7", "e8", Optional.of("Q"), "fen-2")));
    private final JsonMatchSerializer serializer = new JsonMatchSerializer();

    @Test
    void writesTheMatchWithItsMoves() {
        JsonObject json = JsonParser.parseString(serializer.serialize(match)).getAsJsonObject();

        assertThat(json.get("gameId").getAsString()).isEqualTo("game-1");
        assertThat(json.get("whitePlayerId").getAsString()).isEqualTo("white-1");
        assertThat(json.get("blackPlayerId").getAsString()).isEqualTo("black-1");
        assertThat(json.get("result").getAsString()).isEqualTo("DRAW");
        assertThat(json.get("endReason").getAsString()).isEqualTo("STALEMATE");
        assertThat(json.get("endedAt").getAsString()).isEqualTo("2026-12-09T11:00:00Z");
        assertThat(json.get("moveCount").getAsInt()).isEqualTo(2);
        JsonArray moves = json.getAsJsonArray("moves");
        assertThat(moves.get(0).getAsJsonObject().get("promotion").isJsonNull()).isTrue();
        assertThat(moves.get(1).toString()).isEqualTo("{\"ply\":2,\"from\":\"e7\",\"to\":\"e8\",\"promotion\":\"Q\",\"fenAfter\":\"fen-2\"}");
    }

    @Test
    void writesSummariesWithoutMoves() {
        JsonArray json = JsonParser.parseString(serializer.serializeSummaries(List.of(match))).getAsJsonArray();

        assertThat(json).hasSize(1);
        assertThat(json.get(0).getAsJsonObject().get("moveCount").getAsInt()).isEqualTo(2);
        assertThat(json.get(0).getAsJsonObject().has("moves")).isFalse();
    }
}
