package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public enum CastlingRight {
    WHITE_KING_SIDE('K', Piece.WhiteRook, "e1", "g1", "h1", "f1", List.of("f1", "g1"), List.of("f1", "g1")),
    WHITE_QUEEN_SIDE('Q', Piece.WhiteRook, "e1", "c1", "a1", "d1", List.of("b1", "c1", "d1"), List.of("d1", "c1")),
    BLACK_KING_SIDE('k', Piece.BlackRook, "e8", "g8", "h8", "f8", List.of("f8", "g8"), List.of("f8", "g8")),
    BLACK_QUEEN_SIDE('q', Piece.BlackRook, "e8", "c8", "a8", "d8", List.of("b8", "c8", "d8"), List.of("d8", "c8"));

    private final char symbol;
    private final Piece rook;
    private final Square kingFrom;
    private final Square kingTo;
    private final Square rookFrom;
    private final Square rookTo;
    private final List<Square> squaresBetween;
    private final List<Square> kingPath;

    CastlingRight(char symbol, Piece rook, String kingFrom, String kingTo, String rookFrom, String rookTo,
                  List<String> squaresBetween, List<String> kingPath) {
        this.symbol = symbol;
        this.rook = rook;
        this.kingFrom = Square.of(kingFrom);
        this.kingTo = Square.of(kingTo);
        this.rookFrom = Square.of(rookFrom);
        this.rookTo = Square.of(rookTo);
        this.squaresBetween = squaresOf(squaresBetween);
        this.kingPath = squaresOf(kingPath);
    }

    public static CastlingRight fromSymbol(char symbol) {
        for (CastlingRight right : values()) {
            if (right.symbol == symbol) return right;
        }
        throw new IllegalArgumentException("Unknown castling symbol: " + symbol);
    }

    public static Optional<CastlingRight> matching(Move move) {
        for (CastlingRight right : values()) {
            if (right.kingFrom.equals(move.from()) && right.kingTo.equals(move.to())) return Optional.of(right);
        }
        return Optional.empty();
    }

    public boolean isLostBy(Move move) {
        return move.from().equals(kingFrom) || move.from().equals(rookFrom) || move.to().equals(rookFrom);
    }

    public char symbol() {
        return symbol;
    }

    public Piece rook() {
        return rook;
    }

    public Square rookFrom() {
        return rookFrom;
    }

    public Square rookTo() {
        return rookTo;
    }

    public List<Square> squaresBetween() {
        return squaresBetween;
    }

    public List<Square> kingPath() {
        return kingPath;
    }

    private static List<Square> squaresOf(List<String> names) {
        List<Square> squares = new ArrayList<>();
        for (String name : names) {
            squares.add(Square.of(name));
        }
        return List.copyOf(squares);
    }
}
