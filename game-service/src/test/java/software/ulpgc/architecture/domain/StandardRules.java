package software.ulpgc.architecture.domain;

import software.ulpgc.chess.architecture.domain.AttackBasedCheckDetector;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.movements.AnyOfMovement;
import software.ulpgc.chess.architecture.domain.movements.CastlingMovement;
import software.ulpgc.chess.architecture.domain.movements.KnightMovement;
import software.ulpgc.chess.architecture.domain.movements.PawnMovement;
import software.ulpgc.chess.architecture.domain.movements.PieceMovement;
import software.ulpgc.chess.architecture.domain.movements.SlidingMovement;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.domain.rules.NotCapturingOwnPieceRule;
import software.ulpgc.chess.architecture.domain.rules.OriginOccupiedRule;
import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.domain.rules.PromotionRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StandardRules {

    private StandardRules() {
    }

    public static Rule movementRule() {
        return new PieceMovementRule(movements(kingWithCastling()));
    }

    public static Rule attackRule() {
        return new PieceMovementRule(movements(SlidingMovement.king()));
    }

    public static CheckDetector checkDetector() {
        return new AttackBasedCheckDetector(attackRule());
    }

    public static MoveValidator validator() {
        return new MoveValidator(List.of(
                new OriginOccupiedRule(),
                new TurnRule(),
                new NotCapturingOwnPieceRule(),
                movementRule(),
                new PromotionRule(),
                new KingSafetyRule(checkDetector())));
    }

    private static PieceMovement kingWithCastling() {
        return new AnyOfMovement(List.of(SlidingMovement.king(), new CastlingMovement(checkDetector())));
    }

    private static Map<Piece, PieceMovement> movements(PieceMovement king) {
        Map<Piece, PieceMovement> movements = new HashMap<>();
        register(movements, Piece.WhitePawn, Piece.BlackPawn, new PawnMovement());
        register(movements, Piece.WhiteKnight, Piece.BlackKnight, new KnightMovement());
        register(movements, Piece.WhiteBishop, Piece.BlackBishop, SlidingMovement.bishop());
        register(movements, Piece.WhiteRook, Piece.BlackRook, SlidingMovement.rook());
        register(movements, Piece.WhiteQueen, Piece.BlackQueen, SlidingMovement.queen());
        register(movements, Piece.WhiteKing, Piece.BlackKing, king);
        return movements;
    }

    private static void register(Map<Piece, PieceMovement> movements, Piece white, Piece black, PieceMovement movement) {
        movements.put(white, movement);
        movements.put(black, movement);
    }
}
