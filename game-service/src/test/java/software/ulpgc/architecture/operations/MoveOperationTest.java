package software.ulpgc.architecture.operations;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import software.ulpgc.chess.architecture.model.GameClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessRules;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.events.GameEnded;
import software.ulpgc.chess.architecture.model.events.MoveMade;
import software.ulpgc.chess.architecture.operations.support.GameEvents;
import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonMoveDeserializer;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class MoveOperationTest {
    private static final Instant now = Instant.parse("2026-11-28T12:00:00Z");

    private final AtomicReference<Instant> current = new AtomicReference<>(now);
    private final GameRepository games = GameJson.repository(new InMemoryGameStore());
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final RecordingMatchArchive archive = new RecordingMatchArchive();
    private final Operation move = new MoveOperation(games, new JsonMoveDeserializer(), ChessRules.validator(),
            ChessRules.statusEvaluator(), new GameEvents(events, archive, () -> now, new FenPositionSerializer()), current::get);

    @BeforeEach
    void startGame() {
        games.save(Game.waiting("game-1", "white-1").joinedBy("black-1", now));
    }

    @Test
    void playsALegalMoveAndSavesIt() {
        Operation.Output output = move.execute(FakeInput.forGame("game-1", "white-1", "{\"from\":\"e2\",\"to\":\"e4\"}"));

        Game played = GameJson.deserializer().deserialize(output.body());
        assertThat(output.status()).isEqualTo(200);
        assertThat(played.moves()).hasSize(1);
        assertThat(played.position().board().isOccupied(Square.of("e4"))).isTrue();
        assertThat(played.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(played.version()).isEqualTo(2);
        assertThat(games.find("game-1")).contains(played);
    }

    @Test
    void publishesMoveMadeWithThePositionAfterTheMove() {
        move.execute(FakeInput.forGame("game-1", "white-1", "{\"from\":\"e2\",\"to\":\"e4\"}"));

        assertThat(events.published()).containsExactly(new MoveMade("game-1", "white-1", "e2", "e4", null,
                "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", now));
    }

    @Test
    void rejectsAnIllegalMoveWithTheReasonOfTheRule() {
        Operation.Output output = move.execute(FakeInput.forGame("game-1", "white-1", "{\"from\":\"e2\",\"to\":\"e5\"}"));

        assertThat(output).isEqualTo(Operation.Output.badRequest(ChessRules.movementRule().reason()));
        assertThat(games.find("game-1").get().moves()).isEmpty();
        assertThat(events.published()).isEmpty();
    }

    @Test
    void rejectsMovingOutOfTurnOrInSomeoneElsesGame() {
        assertThat(move.execute(FakeInput.forGame("game-1", "black-1", "{\"from\":\"e7\",\"to\":\"e5\"}")))
                .isEqualTo(Operation.Output.badRequest(MoveOperation.notYourTurnReason));
        assertThat(move.execute(FakeInput.forGame("game-1", "stranger", "{\"from\":\"e2\",\"to\":\"e4\"}")))
                .isEqualTo(Operation.Output.forbidden(MoveOperation.notAPlayerReason));
    }

    @Test
    void rejectsAMalformedMove() {
        assertThat(move.execute(FakeInput.forGame("game-1", "white-1", "{\"from\":\"z9\",\"to\":\"e4\"}")))
                .isEqualTo(Operation.Output.badRequest(MoveOperation.invalidMoveFormatReason));
        assertThat(move.execute(FakeInput.forGame("game-1", "white-1", "not json")).status()).isEqualTo(400);
    }

    @Test
    void cannotMoveInAGameThatIsNotInProgressOrDoesNotExist() {
        games.save(Game.waiting("game-2", "white-1"));

        assertThat(move.execute(FakeInput.forGame("game-2", "white-1", "{\"from\":\"e2\",\"to\":\"e4\"}")))
                .isEqualTo(Operation.Output.conflict(MoveOperation.notInProgressReason));
        assertThat(move.execute(FakeInput.forGame("missing", "white-1", "{\"from\":\"e2\",\"to\":\"e4\"}")))
                .isEqualTo(Operation.Output.notFound(RetrieveGameOperation.notFoundReason));
    }

    @Test
    void checkmateEndsTheGameAndPublishesGameEndedWithTheWinner() {
        play("white-1", "f2", "f3");
        play("black-1", "e7", "e5");
        play("white-1", "g2", "g4");

        Operation.Output output = play("black-1", "d8", "h4");

        assertThat(GameJson.deserializer().deserialize(output.body()).status()).isEqualTo(GameStatus.CHECKMATE);
        assertThat(events.published().getLast()).isEqualTo(new GameEnded("game-1", "CHECKMATE", "black-1", now));
        assertThat(play("white-1", "a2", "a3")).isEqualTo(Operation.Output.conflict(MoveOperation.notInProgressReason));
    }

    @Test
    void promotesWithThePieceInTheRequest() {
        FenPositionDeserializer fen = new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());
        games.save(new Game("game-3", "white-1", Optional.of("black-1"), GameStatus.IN_PROGRESS,
                fen.deserialize("7k/P7/8/8/8/8/8/K7 w - - 0 1"), List.of(), GameClock.unlimited(), 1));

        Operation.Output output = move.execute(FakeInput.forGame("game-3", "white-1", "{\"from\":\"a7\",\"to\":\"a8\",\"promotion\":\"Q\"}"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(GameJson.deserializer().deserialize(output.body()).position().board().pieceAt(Square.of("a8")))
                .isEqualTo(Piece.WhiteQueen);
    }

    private Operation.Output play(String player, String from, String to) {
        return move.execute(FakeInput.forGame("game-1", player, "{\"from\":\"" + from + "\",\"to\":\"" + to + "\"}"));
    }

    @Test
    void archivesTheGameExactlyOnceWhenCheckmateEndsIt() {
        play("white-1", "f2", "f3");
        play("black-1", "e7", "e5");
        play("white-1", "g2", "g4");

        assertThat(archive.archived()).isEmpty();
        play("black-1", "d8", "h4");
        play("white-1", "a2", "a3");

        assertThat(archive.archived()).hasSize(1);
        assertThat(archive.archived().getFirst().status()).isEqualTo(GameStatus.CHECKMATE);
        assertThat(archive.archived().getFirst().moves()).hasSize(4);
    }

    @Test
    void eachMoveDiscountsTheTimeOfThePlayerWhoMoved() {
        current.set(now.plusSeconds(40));
        play("white-1", "e2", "e4");
        current.set(now.plusSeconds(55));
        play("black-1", "e7", "e5");

        GameClock clock = games.find("game-1").get().clock();
        assertThat(clock.whiteRemaining()).isEqualTo(Duration.ofSeconds(560));
        assertThat(clock.blackRemaining()).isEqualTo(Duration.ofSeconds(585));
    }

    @Test
    void movingAfterRunningOutOfTimeLosesTheGame() {
        current.set(now.plus(Duration.ofMinutes(11)));

        Operation.Output output = play("white-1", "e2", "e4");

        assertThat(output).isEqualTo(Operation.Output.conflict(MoveOperation.timeRanOutReason));
        assertThat(games.find("game-1").get().status()).isEqualTo(GameStatus.TIMEOUT);
        assertThat(events.published().getLast()).isEqualTo(new GameEnded("game-1", "TIMEOUT", "black-1", now));
        assertThat(archive.archived()).hasSize(1);
    }
}
