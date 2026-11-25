package software.ulpgc.chess.architecture.domain.movements;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class SlidingMovement implements PieceMovement {
    private static final int unlimitedSteps = 7;
    private static final int notAlong = 0;

    private final List<Direction> directions;
    private final int maxSteps;

    public SlidingMovement(List<Direction> directions, int maxSteps) {
        this.directions = List.copyOf(directions);
        this.maxSteps = maxSteps;
    }

    public static SlidingMovement rook() {
        return new SlidingMovement(Direction.straight(), unlimitedSteps);
    }

    public static SlidingMovement bishop() {
        return new SlidingMovement(Direction.diagonal(), unlimitedSteps);
    }

    public static SlidingMovement queen() {
        return new SlidingMovement(Direction.all(), unlimitedSteps);
    }

    public static SlidingMovement king() {
        return new SlidingMovement(Direction.all(), 1);
    }

    @Override
    public boolean allows(Position position, Move move) {
        for (Direction direction : directions) {
            if (reaches(position.board(), move, direction)) return true;
        }
        return false;
    }

    private boolean reaches(Board board, Move move, Direction direction) {
        int steps = stepsAlong(move, direction);
        return steps != notAlong && steps <= maxSteps && isPathClear(board, move, direction, steps);
    }

    private int stepsAlong(Move move, Direction direction) {
        int steps = Math.max(Math.abs(move.fileStep()), Math.abs(move.rankStep()));
        boolean matches = move.fileStep() == direction.fileStep() * steps
                && move.rankStep() == direction.rankStep() * steps;
        return matches ? steps : notAlong;
    }

    private boolean isPathClear(Board board, Move move, Direction direction, int steps) {
        for (int distance = 1; distance < steps; distance++) {
            if (board.isOccupied(direction.from(move.from(), distance))) return false;
        }
        return true;
    }
}
