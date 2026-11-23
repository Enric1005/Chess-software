package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to) {

    public int fileStep() {
        return to.fileIndex() - from.fileIndex();
    }

    public int rankStep() {
        return to.rankIndex() - from.rankIndex();
    }
}
