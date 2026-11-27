package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public record State(Color side, Set<CastlingRight> castlingRights, Optional<Square> enPassantTarget,
                    int halfmoveClock, int fullmoveNumber) {

    public State {
        castlingRights = Set.copyOf(castlingRights);
    }

    public static State initial() {
        return new State(Color.White, EnumSet.allOf(CastlingRight.class), Optional.empty(), 0, 1);
    }

    public State afterMove(boolean resetsHalfmoveClock) {
        return new State(
                side.opposite(),
                castlingRights,
                Optional.empty(),
                nextHalfmoveClock(resetsHalfmoveClock),
                nextFullmoveNumber());
    }

    public State withoutCastlingRights(Set<CastlingRight> lost) {
        Set<CastlingRight> remaining = new HashSet<>(castlingRights);
        remaining.removeAll(lost);
        return new State(side, remaining, enPassantTarget, halfmoveClock, fullmoveNumber);
    }

    public State withEnPassantTarget(Optional<Square> target) {
        return new State(side, castlingRights, target, halfmoveClock, fullmoveNumber);
    }

    private int nextHalfmoveClock(boolean resetsHalfmoveClock) {
        return resetsHalfmoveClock ? 0 : halfmoveClock + 1;
    }

    private int nextFullmoveNumber() {
        return side == Color.Black ? fullmoveNumber + 1 : fullmoveNumber;
    }
}
