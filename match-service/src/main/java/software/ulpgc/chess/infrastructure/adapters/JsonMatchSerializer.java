package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.ports.MatchSerializer;

import java.util.List;

public class JsonMatchSerializer implements MatchSerializer {

    @Override
    public String serialize(Match match) {
        JsonObject json = summaryOf(match);
        json.add("moves", movesOf(match.moves()));
        return json.toString();
    }

    @Override
    public String serializeSummaries(List<Match> matches) {
        JsonArray json = new JsonArray();
        for (Match match : matches) {
            json.add(summaryOf(match));
        }
        return json.toString();
    }

    private JsonObject summaryOf(Match match) {
        JsonObject json = new JsonObject();
        json.addProperty("gameId", match.gameId());
        json.addProperty("whitePlayerId", match.whitePlayerId());
        json.addProperty("blackPlayerId", match.blackPlayerId());
        json.addProperty("result", match.result().name());
        json.addProperty("endReason", match.endReason().name());
        json.addProperty("endedAt", match.endedAt().toString());
        json.addProperty("moveCount", match.moves().size());
        return json;
    }

    private JsonArray movesOf(List<MatchMove> moves) {
        JsonArray json = new JsonArray();
        for (MatchMove move : moves) {
            json.add(moveOf(move));
        }
        return json;
    }

    private JsonObject moveOf(MatchMove move) {
        JsonObject json = new JsonObject();
        json.addProperty("ply", move.ply());
        json.addProperty("from", move.from());
        json.addProperty("to", move.to());
        json.addProperty("promotion", move.promotion().orElse(null));
        json.addProperty("fenAfter", move.fenAfter());
        return json;
    }
}
