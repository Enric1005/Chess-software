package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class NotCapturingOwnPieceRule implements Rule {

    @Override
    public boolean check(Position position, Move move) {
        Board board = position.board();
        if (!board.isOccupied(move.to())) return true;
        return board.pieceAt(move.to()).color() != board.pieceAt(move.from()).color();
    }

    @Override
    public String reason() {
        return "No se puede capturar una pieza de tu mismo color";
    }
}
