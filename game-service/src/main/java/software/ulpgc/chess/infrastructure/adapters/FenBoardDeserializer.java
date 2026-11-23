package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.BoardDeserializer;

import java.util.HashMap;
import java.util.Map;

public class FenBoardDeserializer implements BoardDeserializer {
    private static final int Top_Rank = 7;

    @Override
    public Board deserialize(String fen) {
        return new Board(piecesIn(placementIn(fen)));
    }

    private String placementIn(String fen) {
        return fen.split(" ")[0];
    }

    private Map<Square, Piece> piecesIn(String placement) {
        String[] rows = placement.split("/");
        Map<Square, Piece> pieces = new HashMap<>();
        for (int row = 0; row < rows.length; row++) {
            pieces.putAll(piecesIn(rows[row], Top_Rank - row));
        }
        return pieces;
    }

    private Map<Square, Piece> piecesIn(String row, int rank) {
        Map<Square, Piece> pieces = new HashMap<>();
        int file = 0;
        for (char symbol : row.toCharArray()) {
            file = place(pieces, symbol, file, rank);
        }
        return pieces;
    }

    private int place(Map<Square, Piece> pieces, char symbol, int file, int rank) {
        if (Character.isDigit(symbol)) return file + Character.getNumericValue(symbol);
        pieces.put(Square.of(file, rank), Piece.fromSymbol(symbol));
        return file + 1;
    }
}
