package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatchTest {

    @Test
    void keepsItsOwnCopyOfTheMoves() {
        List<MatchMove> moves = new ArrayList<>(List.of(new MatchMove(1, "e2", "e4", Optional.empty(), "fen-1")));
        Match match = new Match("game-1", "white-1", "black-1", MatchResult.DRAW, EndReason.STALEMATE, Instant.EPOCH, moves);

        moves.clear();

        assertThat(match.moves()).hasSize(1);
        assertThatThrownBy(() -> match.moves().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
