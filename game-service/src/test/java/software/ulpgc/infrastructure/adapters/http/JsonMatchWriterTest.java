package software.ulpgc.infrastructure.adapters.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.http.JsonMatchWriter;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonMatchWriterTest {
    private static final Instant now = Instant.parse("2026-12-09T20:00:00Z");
    private final JsonMatchWriter writer = new JsonMatchWriter(new FenPositionSerializer());
    private final Game started = Game.waiting("game-1", "white-1").joinedBy("black-1", now);

    @Test
    void writesThePlayersTheResultAndTheReason() {
        Game resigned = started.endedAs(GameStatus.RESIGNED);

        JsonObject json = writer.write(resigned, Optional.of("black-1"), now);

        assertThat(json.get("gameId").getAsString()).isEqualTo("game-1");
        assertThat(json.get("whitePlayerId").getAsString()).isEqualTo("white-1");
        assertThat(json.get("blackPlayerId").getAsString()).isEqualTo("black-1");
        assertThat(json.get("result").getAsString()).isEqualTo("BLACK_WINS");
        assertThat(json.get("endReason").getAsString()).isEqualTo("RESIGNED");
        assertThat(json.get("endedAt").getAsString()).isEqualTo("2026-12-09T20:00:00Z");
    }

    @Test
    void aWinOfWhiteAndADrawWithoutWinner() {
        assertThat(writer.write(started.endedAs(GameStatus.TIMEOUT), Optional.of("white-1"), now).get("result").getAsString())
                .isEqualTo("WHITE_WINS");
        assertThat(writer.write(started.endedAs(GameStatus.STALEMATE), Optional.empty(), now).get("result").getAsString())
                .isEqualTo("DRAW");
    }

    @Test
    void writesEachMoveWithThePositionAfterIt() {
        Game played = started.after(moveOf("e2", "e4"), GameStatus.IN_PROGRESS, now)
                .after(moveOf("e7", "e5"), GameStatus.IN_PROGRESS, now)
                .endedAs(GameStatus.RESIGNED);

        JsonArray moves = writer.write(played, Optional.of("white-1"), now).getAsJsonArray("moves");

        assertThat(moves).hasSize(2);
        assertThat(moves.get(0).toString())
                .isEqualTo("{\"from\":\"e2\",\"to\":\"e4\",\"fenAfter\":\"rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1\"}");
        assertThat(moves.get(1).getAsJsonObject().get("fenAfter").getAsString())
                .isEqualTo("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2");
    }

    @Test
    void writesThePromotedPieceInCapitals() {
        Game promoted = new Game("game-1", "white-1", Optional.of("black-1"), GameStatus.IN_PROGRESS,
                started.position(), java.util.List.of(new Move(Square.of("e2"), Square.of("e4"), Optional.of(Piece.fromSymbol('q')))),
                started.clock(), Room.unnamedPublic(), 1);

        JsonObject move = writer.write(promoted, Optional.empty(), now).getAsJsonArray("moves").get(0).getAsJsonObject();

        assertThat(move.get("promotion").getAsString()).isEqualTo("Q");
    }

    private static Move moveOf(String from, String to) {
        return new Move(Square.of(from), Square.of(to), Optional.empty());
    }
}
