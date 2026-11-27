package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LegalMoveFinder {
    private static final int boardSize = 8;

    private final MoveValidator validator;

    public LegalMoveFinder(MoveValidator validator) {
        this.validator = validator;
    }

    public List<Move> legalMoves(Position position) {
        List<Move> moves = new ArrayList<>();
        for (Map.Entry<Square, Piece> entry : position.board().pieces().entrySet()) {
            if (entry.getValue().color() == position.state().side()) moves.addAll(legalMovesFrom(position, entry.getKey()));
        }
        return moves;
    }

    private List<Move> legalMovesFrom(Position position, Square origin) {
        List<Move> moves = new ArrayList<>();
        for (Square destination : allSquares()) {
            moves.addAll(legalCandidates(position, origin, destination));
        }
        return moves;
    }

    private List<Move> legalCandidates(Position position, Square origin, Square destination) {
        List<Move> legal = new ArrayList<>();
        for (Move candidate : candidates(position, origin, destination)) {
            if (validator.isValid(position, candidate)) legal.add(candidate);
        }
        return legal;
    }

    private List<Move> candidates(Position position, Square origin, Square destination) {
        List<Move> candidates = new ArrayList<>();
        candidates.add(new Move(origin, destination));
        for (Piece promotion : promotionsFor(position.board().pieceAt(origin).color())) {
            candidates.add(new Move(origin, destination, Optional.of(promotion)));
        }
        return candidates;
    }

    private List<Piece> promotionsFor(Color color) {
        if (color == Color.White) return List.of(Piece.WhiteQueen, Piece.WhiteRook, Piece.WhiteBishop, Piece.WhiteKnight);
        return List.of(Piece.BlackQueen, Piece.BlackRook, Piece.BlackBishop, Piece.BlackKnight);
    }

    private List<Square> allSquares() {
        List<Square> squares = new ArrayList<>();
        for (int index = 0; index < boardSize * boardSize; index++) {
            squares.add(Square.of(index % boardSize, index / boardSize));
        }
        return squares;
    }
}
