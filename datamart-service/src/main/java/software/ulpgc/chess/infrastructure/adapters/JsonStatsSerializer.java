package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.chess.architecture.model.OpeningStats;
import software.ulpgc.chess.architecture.model.PlayerStats;
import software.ulpgc.chess.architecture.ports.StatsSerializer;

import java.util.List;

public class JsonStatsSerializer implements StatsSerializer {

    @Override
    public String serialize(PlayerStats stats) {
        JsonObject json = new JsonObject();
        json.addProperty("playerId", stats.playerId());
        json.addProperty("played", stats.played());
        json.addProperty("wins", stats.wins());
        json.addProperty("draws", stats.draws());
        json.addProperty("losses", stats.losses());
        json.addProperty("winPercentage", stats.winPercentage());
        json.addProperty("averageDurationSeconds", stats.averageDurationSeconds());
        return json.toString();
    }

    @Override
    public String serialize(List<OpeningStats> openings) {
        JsonArray json = new JsonArray();
        for (OpeningStats opening : openings) {
            json.add(jsonOf(opening));
        }
        return json.toString();
    }

    private JsonObject jsonOf(OpeningStats opening) {
        JsonObject json = new JsonObject();
        json.addProperty("opening", opening.opening());
        json.addProperty("played", opening.played());
        json.addProperty("whiteWins", opening.whiteWins());
        json.addProperty("draws", opening.draws());
        json.addProperty("blackWins", opening.blackWins());
        return json;
    }
}
