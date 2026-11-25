package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;

public record Direction(int fileStep, int rankStep) {

    public static List<Direction> straight() {
        return List.of(new Direction(0, 1), new Direction(0, -1), new Direction(1, 0), new Direction(-1, 0));
    }

    public static List<Direction> diagonal() {
        return List.of(new Direction(1, 1), new Direction(1, -1), new Direction(-1, 1), new Direction(-1, -1));
    }

    public static List<Direction> all() {
        List<Direction> directions = new ArrayList<>(straight());
        directions.addAll(diagonal());
        return List.copyOf(directions);
    }

    public Square from(Square origin, int distance) {
        return Square.of(origin.fileIndex() + fileStep * distance, origin.rankIndex() + rankStep * distance);
    }
}
