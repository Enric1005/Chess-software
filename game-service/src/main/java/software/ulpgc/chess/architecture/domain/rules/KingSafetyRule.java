package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;

public class KingSafetyRule implements Rule {
    private final CheckDetector checkDetector;

    public KingSafetyRule(CheckDetector checkDetector) {
        this.checkDetector = checkDetector;
    }

    @Override
    public boolean check(Position position, Move move) {
        Color mover = position.board().pieceAt(move.from()).color();
        return !checkDetector.isInCheck(position.after(move), mover);
    }

    @Override
    public String reason() {
        return "Ese movimiento deja a tu rey en jaque";
    }
}
