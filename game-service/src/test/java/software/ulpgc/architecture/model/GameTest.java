package software.ulpgc.architecture.model;

import java.time.Duration;
import software.ulpgc.chess.architecture.model.GameClock;
import java.time.Instant;
import software.ulpgc.chess.architecture.model.board.Color;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class GameTest {
    private static final Instant now = Instant.parse("2026-11-28T12:00:00Z");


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
        Game game = new Game("game-1", "white-1", Optional.of("black-1"), GameStatus.IN_PROGRESS, Position.initial(), moves, GameClock.unlimited(), Room.unnamedPublic(), 1);

        moves.clear();

        assertThat(game.moves()).hasSize(1);
    }

    @Test
    void joiningAddsBlackStartsTheGameAndBumpsTheVersion() {
        Game joined = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

        assertThat(joined.blackPlayerId()).contains("black-1");
        assertThat(joined.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(joined.version()).isEqualTo(1);
    }

    @Test
    void playingAMoveUpdatesPositionMovesStatusAndVersion() {
        Move kingPawn = new Move(Square.of("e2"), Square.of("e4"));
        Game started = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

        Game played = started.after(kingPawn, GameStatus.IN_PROGRESS, now);

        assertThat(played.position()).isEqualTo(Position.initial().after(kingPawn));
        assertThat(played.moves()).containsExactly(kingPawn);
        assertThat(played.version()).isEqualTo(2);
        assertThat(started.moves()).isEmpty();
    }

    @Test
    void knowsTheColorOfEachPlayer() {
        Game game = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

        assertThat(game.colorOf("white-1")).contains(Color.White);
        assertThat(game.colorOf("black-1")).contains(Color.Black);
        assertThat(game.colorOf("stranger")).isEmpty();
        assertThat(game.playerOf(Color.Black)).contains("black-1");
        assertThat(Game.waiting("game-2", "white-1").playerOf(Color.Black)).isEmpty();
    }

    @Test
    void endingKeepsPlayersAndPositionAndBumpsTheVersion() {
        Game started = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

        Game ended = started.endedAs(GameStatus.RESIGNED);

        assertThat(ended.status()).isEqualTo(GameStatus.RESIGNED);
        assertThat(ended.position()).isEqualTo(started.position());
        assertThat(ended.blackPlayerId()).contains("black-1");
        assertThat(ended.version()).isEqualTo(2);
    }

    @Test
    void joiningStartsTheClockAndMovingRunsIt() {
        Game started = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

        Game played = started.after(new Move(Square.of("e2"), Square.of("e4")), GameStatus.IN_PROGRESS, now.plusSeconds(30));

        assertThat(started.clock().turnStartedAt()).contains(now);
        assertThat(played.clock().whiteRemaining()).isEqualTo(Duration.ofSeconds(570));
        assertThat(played.sideToMove()).isEqualTo(Color.Black);
    }

    @Test
    void readingTheClockOnlyAffectsGamesInProgress() {
        Game waiting = Game.waiting("game-1", "white-1");
        Game started = waiting.joinedBy("black-1", now);

        assertThat(waiting.clockReadAt(now.plusSeconds(60))).isEqualTo(waiting);
        assertThat(started.clockReadAt(now.plusSeconds(60)).clock().whiteRemaining()).isEqualTo(Duration.ofSeconds(540));
        assertThat(started.clockReadAt(now.plusSeconds(60)).version()).isEqualTo(started.version());
    }

    @Test
    void hidesAPrivateRoomThatWaitsFromEveryoneButItsCreator() {
        Game privateRoom = Game.waiting("game-1", "white-1", GameClock.unlimited(), new Room(Optional.empty(), Optional.of("K7P2QX")));
        Game publicRoom = Game.waiting("game-2", "white-1");

        assertThat(privateRoom.isHiddenFrom("black-1")).isTrue();
        assertThat(privateRoom.isHiddenFrom("white-1")).isFalse();
        assertThat(privateRoom.joinedBy("black-1", Instant.parse("2026-12-09T12:00:00Z")).isHiddenFrom("other-1")).isFalse();
        assertThat(publicRoom.isHiddenFrom("black-1")).isFalse();
    }
}
