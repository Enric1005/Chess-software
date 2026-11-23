package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class OriginOccupiedRule implements Rule {

    @Override
    public boolean check(Position position, Move move) {
        return position.board().isOccupied(move.from());
    }

    @Override
    public String reason() {
        return "No hay una pieza en la casilla que quieres desplazar";
    }
}
