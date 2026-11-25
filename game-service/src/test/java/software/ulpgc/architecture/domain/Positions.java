package software.ulpgc.architecture.domain;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class Positions {

    private Positions() {
    }

    public static Position initial() {
        return new Position(Board.initial(), new State(Color.White, Set.of(), Optional.empty(), 0, 1));
    }

    public static Position with(Color side, Map<Square, Piece> pieces) {
        return new Position(new Board(pieces), new State(side, Set.of(), Optional.empty(), 0, 1));
    }

    public static Move move(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }

    public static Position with(Color side, Map<Square, Piece> pieces, Set<CastlingRight> rights, Optional<Square> enPassantTarget) {
        return new Position(new Board(pieces), new State(side, rights, enPassantTarget, 0, 1));
    }
}
