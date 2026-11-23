package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class TurnRule implements Rule {

    @Override
    public boolean check(Position position, Move move) {
        return position.board().pieceAt(move.from()).color() == position.state().side();
    }

    @Override
    public String reason() {
        return "Esa pieza no se puede mover";
    }
}
