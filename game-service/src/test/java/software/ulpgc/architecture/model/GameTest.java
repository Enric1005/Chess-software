package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class GameTest {

    @Test
    void newGameWaitsForAnOpponentInTheInitialPosition() {
        Game game = Game.waiting("game-1", "white-1");

        assertThat(game.status()).isEqualTo(GameStatus.WAITING);
        assertThat(game.blackPlayerId()).isEmpty();
        assertThat(game.position()).isEqualTo(Position.initial());
        assertThat(game.moves()).isEmpty();
        assertThat(game.version()).isZero();
    }

    @Test
    void keepsADefensiveCopyOfItsMoves() {
        List<Move> moves = new ArrayList<>(List.of(new Move(Square.of("e2"), Square.of("e4"))));
        Game game = new Game("game-1", "white-1", Optional.of("black-1"), GameStatus.IN_PROGRESS, Position.initial(), moves, 1);

        moves.clear();

        assertThat(game.moves()).hasSize(1);
    }
}
