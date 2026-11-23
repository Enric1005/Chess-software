package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;

public record State(Color side, Set<CastlingRight> castlingRights, Optional<Square> enPassantTarget,
                    int halfmoveClock, int fullmoveNumber) {

    public State {
        castlingRights = Set.copyOf(castlingRights);
    }

    public State afterMove(boolean resetsHalfmoveClock) {
        return new State(
                side.opposite(),
                castlingRights,
                Optional.empty(),
                nextHalfmoveClock(resetsHalfmoveClock),
                nextFullmoveNumber());
    }

    private int nextHalfmoveClock(boolean resetsHalfmoveClock) {
        return resetsHalfmoveClock ? 0 : halfmoveClock + 1;
    }

    private int nextFullmoveNumber() {
        return side == Color.Black ? fullmoveNumber + 1 : fullmoveNumber;
    }
}
