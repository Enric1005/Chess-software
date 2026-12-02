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

    static PreparedStatement bind(PreparedStatement statement, Game game, String json) throws SQLException {
        statement.setString(1, game.whitePlayerId());
        statement.setString(2, game.blackPlayerId().orElse(null));
        statement.setString(3, game.status().name());
        statement.setString(4, json);
        statement.setInt(5, game.version());
        statement.setString(6, game.id());
        return statement;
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
