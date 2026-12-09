package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessRules;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.ResignOperation;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.support.PlayerHeader;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JsonMoveDeserializer;

import java.time.Instant;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ResignOperationTest {
    private static final Instant now = Instant.parse("2026-11-28T13:00:00Z");

    private final GameRepository games = GameJson.repository(new InMemoryGameStore());
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final RecordingMatchArchive archive = new RecordingMatchArchive();
    private final GameEvents gameEvents = TestGameEvents.recordingInto(events, archive, () -> now);
    private final Operation resign = new ResignOperation(games, gameEvents);

    @BeforeEach
    void startGame() {
        games.save(Game.waiting("game-1", "white-1").joinedBy("black-1", now));
    }

    @Test
    void resigningEndsTheGameAndTheOpponentWins() {
        Operation.Output output = resign.execute(FakeInput.forGame("game-1", "black-1", ""));

        assertThat(output.status()).isEqualTo(200);
        assertThat(games.find("game-1").get().status()).isEqualTo(GameStatus.RESIGNED);
        assertThat(events.published()).containsExactly(new GameEnded("game-1", "RESIGNED", "white-1", now));
    }

    @Test
    void cannotMoveAfterResigning() {
        resign.execute(FakeInput.forGame("game-1", "white-1", ""));
        Operation move = new MoveOperation(games, new JsonMoveDeserializer(), ChessRules.validator(), ChessRules.statusEvaluator(), gameEvents, () -> now);

        assertThat(move.execute(FakeInput.forGame("game-1", "white-1", "{\"from\":\"e2\",\"to\":\"e4\"}")))
                .isEqualTo(Operation.Output.conflict(MoveOperation.notInProgressReason));
    }

    @Test
    void onlyPlayersOfAGameInProgressCanResign() {
        games.save(Game.waiting("game-2", "white-1"));

        assertThat(resign.execute(FakeInput.forGame("game-1", "stranger", "")))
                .isEqualTo(Operation.Output.forbidden(MoveOperation.notAPlayerReason));
        assertThat(resign.execute(FakeInput.forGame("game-2", "white-1", "")))
                .isEqualTo(Operation.Output.conflict(MoveOperation.notInProgressReason));
        assertThat(events.published()).isEmpty();
    }

    @Test
    void answersNotFoundAndBadRequest() {
        assertThat(resign.execute(FakeInput.forGame("missing", "white-1", "")))
                .isEqualTo(Operation.Output.notFound(RetrieveGameOperation.notFoundReason));
        assertThat(resign.execute(FakeInput.withPathParam("id", "game-1")))
                .isEqualTo(Operation.Output.badRequest(PlayerHeader.missingReason));
    }

    @Test
    void archivesTheResignedGameExactlyOnce() {
        resign.execute(FakeInput.forGame("game-1", "white-1", ""));
        resign.execute(FakeInput.forGame("game-1", "black-1", ""));

        assertThat(archive.archived()).hasSize(1);
        assertThat(archive.archived().getFirst().status()).isEqualTo(GameStatus.RESIGNED);
        assertThat(archive.winners()).containsExactly(Optional.of("black-1"));
    }
}
