package software.ulpgc.architecture.model.board;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PieceTest {

    @Test
    void usesUppercaseSymbolsForWhiteAndLowercaseForBlack() {
        assertThat(Piece.WhiteKnight.symbol()).isEqualTo('N');
        assertThat(Piece.BlackQueen.symbol()).isEqualTo('q');
    }

    @Test
    void recoversEveryPieceFromItsSymbol() {
        for (Piece piece : Piece.values()) {
            assertThat(Piece.fromSymbol(piece.symbol())).isEqualTo(piece);
        }
    }

    @Test
    void rejectsUnknownSymbol() {
        assertThatThrownBy(() -> Piece.fromSymbol('x')).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void knowsItsColor() {
        assertThat(Piece.WhiteRook.color()).isEqualTo(Color.White);
        assertThat(Piece.BlackPawn.color()).isEqualTo(Color.Black);
    }
}
