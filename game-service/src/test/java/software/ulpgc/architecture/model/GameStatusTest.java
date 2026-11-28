package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.GameStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GameStatusTest {

    @Test
    void onlyWaitingAndInProgressAreNotFinished() {
        assertThat(GameStatus.WAITING.isFinished()).isFalse();
        assertThat(GameStatus.IN_PROGRESS.isFinished()).isFalse();
        for (GameStatus status : List.of(GameStatus.CHECKMATE, GameStatus.STALEMATE, GameStatus.DRAW,
                GameStatus.RESIGNED, GameStatus.ABANDONED, GameStatus.TIMEOUT)) {
            assertThat(status.isFinished()).as(status.name()).isTrue();
        }
    }
}
