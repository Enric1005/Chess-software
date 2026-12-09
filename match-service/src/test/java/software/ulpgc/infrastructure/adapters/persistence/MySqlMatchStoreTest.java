package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.chess.architecture.model.EndReason;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchMove;
import software.ulpgc.chess.architecture.model.MatchResult;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlMatchStore;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlMatchStoreTest {
    private static final List<MatchMove> foolsMate = List.of(
            new MatchMove(1, "f2", "f3", Optional.empty(), "rnbqkbnr/pppppppp/8/8/8/5P2/PPPPP1PP/RNBQKBNR b KQkq - 0 1"),
            new MatchMove(2, "e7", "e5", Optional.empty(), "rnbqkbnr/pppp1ppp/8/4p3/8/5P2/PPPPP1PP/RNBQKBNR w KQkq - 0 2"),
            new MatchMove(3, "g2", "g4", Optional.empty(), "rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2"),
            new MatchMove(4, "d8", "h4", Optional.empty(), "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3"));
    private final MySqlDatabase database =
            new MySqlDatabase(System.getenv("MYSQL_URL"), System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
    private final String prefix = "Test_" + UUID.randomUUID().toString().substring(0, 8);
    private final String white = prefix + "-white";
    private final String black = prefix + "-black";
    private MySqlMatchStore store;

    @BeforeEach
    void connect() {
        store = new MySqlMatchStore(database).createTablesIfMissing();
    }

    @AfterEach
    void removeTestMatches() {
        database.run(connection -> connection.prepareStatement("DELETE FROM matches WHERE game_id LIKE 'Test\\_%'").executeUpdate());
    }

    @Test
    void addsAMatchWithItsMovesAndFindsIt() {
        Match match = matchOf("game-1", Instant.parse("2026-12-09T10:00:00.123Z"), foolsMate);

        assertThat(store.add(match)).isTrue();

        assertThat(store.find(match.gameId())).contains(match);
    }

    @Test
    void keepsThePromotedPiece() {
        MatchMove promotion = new MatchMove(1, "e7", "e8", Optional.of("Q"), "4Q3/8/8/8/8/8/8/4K2k b - - 0 1");
        Match match = matchOf("game-1", Instant.parse("2026-12-09T10:00:00Z"), List.of(promotion));

        store.add(match);

        assertThat(store.find(match.gameId()).orElseThrow().moves()).containsExactly(promotion);
    }

    @Test
    void doesNotAddTheSameGameTwice() {
        Match match = matchOf("game-1", Instant.parse("2026-12-09T10:00:00Z"), foolsMate);
        store.add(match);

        assertThat(store.add(matchOf("game-1", Instant.parse("2026-12-09T11:00:00Z"), List.of()))).isFalse();
        assertThat(store.find(match.gameId())).contains(match);
    }

    @Test
    void findsTheMatchesOfAPlayerWithTheLatestFirst() {
        Match older = matchOf("game-1", Instant.parse("2026-12-09T10:00:00Z"), foolsMate);
        Match newer = matchOf("game-2", Instant.parse("2026-12-09T11:00:00Z"), List.of());
        Match others = new Match(prefix + "-game-3", prefix + "-other", prefix + "-rival", MatchResult.DRAW,
                EndReason.DRAW, Instant.parse("2026-12-09T12:00:00Z"), List.of());
        store.add(older);
        store.add(newer);
        store.add(others);

        assertThat(store.findByPlayer(white)).containsExactly(newer, older);
        assertThat(store.findByPlayer(black)).containsExactly(newer, older);
    }

    @Test
    void anUnknownGameOrPlayerIsEmpty() {
        assertThat(store.find(prefix + "-unknown")).isEmpty();
        assertThat(store.findByPlayer(prefix + "-unknown")).isEmpty();
    }

    private Match matchOf(String game, Instant endedAt, List<MatchMove> moves) {
        return new Match(prefix + "-" + game, white, black, MatchResult.BLACK_WINS, EndReason.CHECKMATE, endedAt, moves);
    }
}
