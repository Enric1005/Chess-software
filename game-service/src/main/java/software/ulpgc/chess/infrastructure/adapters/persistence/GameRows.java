package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Game;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class GameRows {

    private GameRows() {
    }

    static Object[] valuesOf(Game game, String json) {
        return new Object[]{
                game.whitePlayerId(),
                game.blackPlayerId().orElse(null),
                game.status().name(),
                game.room().name().orElse(null),
                game.room().code().orElse(null),
                json,
                game.version(),
                game.id()};
    }

    static List<String> dataOf(PreparedStatement statement) throws SQLException {
        ResultSet rows = statement.executeQuery();
        List<String> games = new ArrayList<>();
        while (rows.next()) {
            games.add(rows.getString("data"));
        }
        return games;
    }
}
