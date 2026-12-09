package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;
import software.ulpgc.chess.architecture.ports.SessionSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonSessionSerializer;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonSessionSerializerTest {
    private static final Instant expiresAt = Instant.parse("2026-12-15T10:00:00Z");
    private final SessionSerializer serializer = new JsonSessionSerializer();

    @Test
    void writesTheSessionOfAPlayer() {
        Session session = new Session("token-1", Optional.of("account-1"), Optional.of("player-1"), Role.PLAYER, Optional.of(expiresAt));

        assertThat(serializer.serialize(session)).isEqualTo(
                "{\"token\":\"token-1\",\"accountId\":\"account-1\",\"playerId\":\"player-1\",\"role\":\"PLAYER\",\"expiresAt\":\"2026-12-15T10:00:00Z\"}");
    }

    @Test
    void writesNullForMissingValues() {
        Session session = new Session("token-1", Optional.empty(), Optional.empty(), Role.SPECTATOR, Optional.empty());

        assertThat(serializer.serialize(session)).isEqualTo(
                "{\"token\":\"token-1\",\"accountId\":null,\"playerId\":null,\"role\":\"SPECTATOR\",\"expiresAt\":null}");
    }
}
