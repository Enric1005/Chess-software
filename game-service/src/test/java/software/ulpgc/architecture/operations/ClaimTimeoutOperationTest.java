package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.operations.ClaimTimeoutOperation;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class ClaimTimeoutOperationTest {
    private static final Instant start = Instant.parse("2026-11-28T12:00:00Z");

    private final AtomicReference<Instant> now = new AtomicReference<>(start);
    private final GameRepository games = GameJson.repository(new InMemoryGameStore());
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final RecordingMatchArchive archive = new RecordingMatchArchive();
    private final Operation claim = new ClaimTimeoutOperation(games,
            new GameEvents(events, archive, now::get, new FenPositionSerializer()), now::get);

    @Test
    void theOpponentWinsWhenTheSideToMoveRunsOutOfTime() {
        games.save(Game.waiting("game-1", "white-1", GameClock.limitedTo(Duration.ofMinutes(3))).joinedBy("black-1", start));
        now.set(start.plus(Duration.ofMinutes(3)));

        Operation.Output output = claim.execute(FakeInput.forGame("game-1", "black-1", ""));

        assertThat(output.status()).isEqualTo(200);
        assertThat(games.find("game-1").get().status()).isEqualTo(GameStatus.TIMEOUT);
        assertThat(events.published()).containsExactly(new GameEnded("game-1", "TIMEOUT", "black-1", now.get()));
        assertThat(archive.archived()).hasSize(1);
    }

    @Test
    void cannotClaimWhileTheOpponentStillHasTime() {
        games.save(Game.waiting("game-1", "white-1", GameClock.limitedTo(Duration.ofMinutes(3))).joinedBy("black-1", start));
        now.set(start.plusSeconds(179));

        assertThat(claim.execute(FakeInput.forGame("game-1", "black-1", "")))
                .isEqualTo(Operation.Output.conflict(ClaimTimeoutOperation.opponentStillOnTimeReason));
        assertThat(events.published()).isEmpty();
    }

    @Test
    void cannotClaimOnYourOwnTurn() {
        games.save(Game.waiting("game-1", "white-1", GameClock.limitedTo(Duration.ofMinutes(3))).joinedBy("black-1", start));
        now.set(start.plus(Duration.ofMinutes(10)));

        assertThat(claim.execute(FakeInput.forGame("game-1", "white-1", "")))
                .isEqualTo(Operation.Output.badRequest(ClaimTimeoutOperation.yourTurnReason));
    }

    @Test
    void unlimitedGamesCanBeClaimedAfterADayWithoutMoves() {
        games.save(Game.waiting("game-1", "white-1", GameClock.unlimited()).joinedBy("black-1", start));

        now.set(start.plus(Duration.ofHours(23)));
        assertThat(claim.execute(FakeInput.forGame("game-1", "black-1", "")).status()).isEqualTo(409);

        now.set(start.plus(GameClock.inactivityLimit));
        assertThat(claim.execute(FakeInput.forGame("game-1", "black-1", "")).status()).isEqualTo(200);
        assertThat(games.find("game-1").get().status()).isEqualTo(GameStatus.TIMEOUT);
    }

    @Test
    void onlyPlayersOfAGameInProgressCanClaim() {
        games.save(Game.waiting("game-1", "white-1"));
        games.save(Game.waiting("game-2", "white-2").joinedBy("black-2", start));

        assertThat(claim.execute(FakeInput.forGame("game-1", "white-1", "")))
                .isEqualTo(Operation.Output.conflict(MoveOperation.notInProgressReason));
        assertThat(claim.execute(FakeInput.forGame("game-2", "stranger", "")))
                .isEqualTo(Operation.Output.forbidden(MoveOperation.notAPlayerReason));
    }
}
