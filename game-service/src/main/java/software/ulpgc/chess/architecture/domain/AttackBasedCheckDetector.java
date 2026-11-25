package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;

public class AttackBasedCheckDetector implements CheckDetector {
    private final Rule movementRule;

    public AttackBasedCheckDetector(Rule movementRule) {
        this.movementRule = movementRule;
    }

    @Override
    public boolean isInCheck(Position position, Color color) {
        Optional<Square> king = kingSquare(position, color);
        if (king.isEmpty()) return false;
        return isAttacked(position, king.get(), color.opposite());
    }

    private Optional<Square> kingSquare(Position position, Color color) {
        for (Map.Entry<Square, Piece> entry : position.board().pieces().entrySet()) {
            if (isKingOf(entry.getValue(), color)) return Optional.of(entry.getKey());
        }
        return Optional.empty();
    }

    private boolean isKingOf(Piece piece, Color color) {
        return piece.isKing() && piece.color() == color;
    }

    private boolean isAttacked(Position position, Square target, Color attacker) {
        for (Map.Entry<Square, Piece> entry : position.board().pieces().entrySet()) {
            if (attacks(position, entry, target, attacker)) return true;
        }
        return false;
    }

    private boolean attacks(Position position, Map.Entry<Square, Piece> entry, Square target, Color attacker) {
        return entry.getValue().color() == attacker
                && movementRule.check(position, new Move(entry.getKey(), target));
    }
}
