package software.ulpgc.infrastructure.adapters.http;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.MatchArchive;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.http.HttpMatchArchive;
import software.ulpgc.chess.infrastructure.adapters.http.JsonMatchWriter;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class HttpMatchArchiveTest {
    private static final Instant now = Instant.parse("2026-12-09T20:00:00Z");
    private final Game resigned = Game.waiting("game-1", "white-1").joinedBy("black-1", now).endedAs(GameStatus.RESIGNED);

    @Test
    void sendsTheFinishedGameToTheMatchService() throws IOException {
        try (FakeService service = FakeService.answering(201, "{}")) {
            archiveOf(service.url()).archive(resigned, Optional.of("white-1"));

            assertThat(service.requests()).hasSize(1);
            assertThat(service.requests().getFirst())
                    .startsWith("POST /matches {\"gameId\":\"game-1\"")
                    .contains("\"result\":\"WHITE_WINS\"", "\"endReason\":\"RESIGNED\"", "\"moves\":[]");
        }
    }

    @Test
    void aRejectedOrUnreachableArchiveDoesNotStopTheGame() throws IOException {
        try (FakeService service = FakeService.answering(400, "Faltan datos")) {
            assertThatCode(() -> archiveOf(service.url()).archive(resigned, Optional.empty())).doesNotThrowAnyException();
        }
        assertThatCode(() -> archiveOf("http://localhost:1").archive(resigned, Optional.empty())).doesNotThrowAnyException();
    }

    private MatchArchive archiveOf(String url) {
        return new HttpMatchArchive(url, new JsonMatchWriter(new FenPositionSerializer()), () -> now);
    }
}
