package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

public record Move(Square from, Square to, Optional<Piece> promotion) {

    public Move(Square from, Square to) {
        this(from, to, Optional.empty());
    }

    public int fileStep() {
        return to.fileIndex() - from.fileIndex();
    }

    public int rankStep() {
        return to.rankIndex() - from.rankIndex();
    }
}
