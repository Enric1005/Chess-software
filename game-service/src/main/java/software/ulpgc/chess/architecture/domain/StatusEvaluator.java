package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.ArrayList;
import java.util.List;

public class StatusEvaluator {
    private static final int fiftyMoveRuleHalfmoves = 100;

    private final LegalMoveFinder legalMoveFinder;
    private final CheckDetector checkDetector;

    public StatusEvaluator(LegalMoveFinder legalMoveFinder, CheckDetector checkDetector) {
        this.legalMoveFinder = legalMoveFinder;
        this.checkDetector = checkDetector;
    }

    public GameStatus evaluate(Position position) {
        if (legalMoveFinder.legalMoves(position).isEmpty()) return statusWithoutMoves(position);
        if (isDraw(position)) return GameStatus.DRAW;
        return GameStatus.IN_PROGRESS;
    }

    private GameStatus statusWithoutMoves(Position position) {
        if (checkDetector.isInCheck(position, position.state().side())) return GameStatus.CHECKMATE;
        return GameStatus.STALEMATE;
    }

    private boolean isDraw(Position position) {
        return position.state().halfmoveClock() >= fiftyMoveRuleHalfmoves || hasInsufficientMaterial(position.board());
    }

    private boolean hasInsufficientMaterial(Board board) {
        List<Piece> pieces = piecesOtherThanKings(board);
        if (pieces.isEmpty()) return true;
        return pieces.size() == 1 && isMinorPiece(pieces.get(0));
    }

    private List<Piece> piecesOtherThanKings(Board board) {
        List<Piece> pieces = new ArrayList<>();
        for (Piece piece : board.pieces().values()) {
            if (!piece.isKing()) pieces.add(piece);
        }
        return pieces;
    }

    private boolean isMinorPiece(Piece piece) {
        return piece.isBishop() || piece.isKnight();
    }
}
