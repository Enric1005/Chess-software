package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

public class PromotionRule implements Rule {
    private static final int whiteLastRank = 7;
    private static final int blackLastRank = 0;

    @Override
    public boolean check(Position position, Move move) {
        Piece piece = position.board().pieceAt(move.from());
        if (!reachesLastRank(piece, move)) return move.promotion().isEmpty();
        return move.promotion().isPresent() && isValidPromotion(piece.color(), move.promotion().get());
    }

    @Override
    public String reason() {
        return "Al llegar a la última fila el peón debe transformarse en dama, torre, alfil o caballo";
    }

    private boolean reachesLastRank(Piece piece, Move move) {
        return piece.isPawn() && move.to().rankIndex() == lastRankOf(piece.color());
    }

    private int lastRankOf(Color color) {
        return color == Color.White ? whiteLastRank : blackLastRank;
    }

    private boolean isValidPromotion(Color color, Piece promotion) {
        return promotion.color() == color && !promotion.isPawn() && !promotion.isKing();
    }
}
