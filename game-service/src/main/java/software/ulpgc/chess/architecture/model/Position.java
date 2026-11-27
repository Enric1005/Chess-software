package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public record Position(Board board, State state) {

    public static Position initial() {
        return new Position(Board.initial(), State.initial());
    }

    public Position after(Move move) {
        return new Position(boardAfter(move), stateAfter(move));
    }

    private Board boardAfter(Move move) {
        Board moved = board.move(move.from(), move.to());
        if (move.promotion().isPresent()) return moved.placing(move.to(), move.promotion().get());
        if (isEnPassantCapture(move)) return moved.without(enPassantVictim(move));
        Optional<CastlingRight> castling = castlingOf(move);
        if (castling.isEmpty()) return moved;
        return moved.move(castling.get().rookFrom(), castling.get().rookTo());
    }

    private State stateAfter(Move move) {
        return state.afterMove(resetsHalfMoveClock(move))
                .withoutCastlingRights(castlingRightsLostBy(move))
                .withEnPassantTarget(enPassantTargetAfter(move));
    }

    private boolean resetsHalfMoveClock(Move move) {
        return movingPiece(move).isPawn() || isCapture(move);
    }

    private Piece movingPiece(Move move) {
        return board.pieceAt(move.from());
    }

    private boolean isCapture(Move move) {
        return board.isOccupied(move.to());
    }

    private boolean isEnPassantCapture(Move move) {
        return movingPiece(move).isPawn() && state.enPassantTarget().equals(Optional.of(move.to()));
    }

    private Square enPassantVictim(Move move) {
        return Square.of(move.to().fileIndex(), move.from().rankIndex());
    }

    private Optional<CastlingRight> castlingOf(Move move) {
        if (!movingPiece(move).isKing()) return Optional.empty();
        return CastlingRight.matching(move);
    }

    private Set<CastlingRight> castlingRightsLostBy(Move move) {
        Set<CastlingRight> lost = new HashSet<>();
        for (CastlingRight right : state.castlingRights()) {
            if (right.isLostBy(move)) lost.add(right);
        }
        return lost;
    }

    private Optional<Square> enPassantTargetAfter(Move move) {
        if (!movingPiece(move).isPawn() || Math.abs(move.rankStep()) != 2) return Optional.empty();
        return Optional.of(Square.of(move.from().fileIndex(), move.from().rankIndex() + move.rankStep() / 2));
    }
}
