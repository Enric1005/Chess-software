package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;
import software.ulpgc.chess.architecture.ports.MatchDeserializer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class JsonMatchDeserializer implements MatchDeserializer {
    private static final Pattern square = Pattern.compile("[a-h][1-8]");
    private static final Pattern promotionPiece = Pattern.compile("[QRBN]");

    @Override
    public Optional<Match> deserialize(String body) {
        try {
            return Optional.of(matchIn(JsonParser.parseString(body).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private Match matchIn(JsonObject json) {
        return new Match(
                textOf(json, "gameId"),
                textOf(json, "whitePlayerId"),
                textOf(json, "blackPlayerId"),
                MatchResult.valueOf(textOf(json, "result")),
                EndReason.valueOf(textOf(json, "endReason")),
                Instant.parse(textOf(json, "endedAt")),
                movesIn(json.getAsJsonArray("moves")));
    }

    private List<MatchMove> movesIn(JsonArray json) {
        List<MatchMove> moves = new ArrayList<>();
        for (JsonElement move : json) {
            moves.add(moveIn(move.getAsJsonObject(), moves.size() + 1));
        }
        return moves;
    }

    private MatchMove moveIn(JsonObject json, int ply) {
        return new MatchMove(ply, matching(textOf(json, "from"), square), matching(textOf(json, "to"), square),
                promotionIn(json), textOf(json, "fenAfter"));
    }

    private Optional<String> promotionIn(JsonObject json) {
        if (!json.has("promotion") || json.get("promotion").isJsonNull()) return Optional.empty();
        return Optional.of(matching(json.get("promotion").getAsString(), promotionPiece));
    }

    private String textOf(JsonObject json, String field) {
        String text = json.get(field).getAsString().strip();
        if (text.isEmpty()) throw new IllegalArgumentException("Empty field " + field);
        return text;
    }

    private String matching(String text, Pattern pattern) {
        if (!pattern.matcher(text).matches()) throw new IllegalArgumentException("Unexpected value " + text);
        return text;
    }
}
