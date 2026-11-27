package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.PositionSerializer;

import java.util.ArrayList;
import java.util.List;

public class FenPositionSerializer implements PositionSerializer {
    private static final int boardSize = 8;
    private static final String none = "-";

    @Override
    public String serialize(Position position) {
        return placementOf(position.board()) + " " + metadataOf(position.state());
    }

    private String placementOf(Board board) {
        List<String> rows = new ArrayList<>();
        for (int rank = boardSize - 1; rank >= 0; rank--) {
            rows.add(rowOf(board, rank));
        }
        return String.join("/", rows);
    }

    private String rowOf(Board board, int rank) {
        StringBuilder row = new StringBuilder();
        int emptySquares = 0;
        for (int file = 0; file < boardSize; file++) {
            emptySquares = append(row, board, Square.of(file, rank), emptySquares);
        }
        appendEmptySquares(row, emptySquares);
        return row.toString();
    }

    private int append(StringBuilder row, Board board, Square square, int emptySquares) {
        if (!board.isOccupied(square)) return emptySquares + 1;
        appendEmptySquares(row, emptySquares);
        row.append(board.pieceAt(square).symbol());
        return 0;
    }

    private void appendEmptySquares(StringBuilder row, int emptySquares) {
        if (emptySquares > 0) row.append(emptySquares);
    }

    private String metadataOf(State state) {
        return String.join(" ",
                state.side() == Color.White ? "w" : "b",
                castlingRightsOf(state),
                state.enPassantTarget().map(Square::notation).orElse(none),
                String.valueOf(state.halfmoveClock()),
                String.valueOf(state.fullmoveNumber()));
    }

    private String castlingRightsOf(State state) {
        StringBuilder rights = new StringBuilder();
        for (CastlingRight right : CastlingRight.values()) {
            if (state.castlingRights().contains(right)) rights.append(right.symbol());
        }
        return rights.isEmpty() ? none : rights.toString();
    }
}
