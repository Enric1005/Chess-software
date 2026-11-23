package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;

public record Position(Board board, State state) {

    public Position after(Move move) {
        return new Position(
                board.move(move.from(), move.to()),
                state.afterMove(resetsHalfMoveClock(move)));
    }

    private boolean resetsHalfMoveClock(Move move) {
        return movingPiece(move).isPawn() || isCapture(move);
    }

    private Piece movingPiece(Move move) {
        return board.pieces().get(move.from());
    }

    private boolean isCapture(Move move) {
        return board.pieces().containsKey(move.to());
    }
}
