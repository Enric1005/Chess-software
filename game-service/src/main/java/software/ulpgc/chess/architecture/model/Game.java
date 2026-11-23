package software.ulpgc.chess.architecture.model;
import java.util.Iterator;
import java.util.List;

public class Game implements Iterable<Position> {
    private List<Move> move;

    @Override
    public Iterator<Position> iterator() {
        return null;
    }
}
