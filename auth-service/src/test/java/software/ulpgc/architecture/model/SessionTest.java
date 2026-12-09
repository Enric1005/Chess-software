package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.Session;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class SessionTest {

    @Test
    void theSessionOfAnAccountLastsSevenDays() {
        Account account = new Account("account-1", "ana", Role.PLAYER);

        Session session = Session.ofAccount("token-1", account, Optional.of("player-1"), Instant.parse("2026-12-08T10:00:00.123Z"));

        assertThat(session).isEqualTo(new Session("token-1", Optional.of("account-1"), Optional.of("player-1"), Role.PLAYER,
                Optional.of(Instant.parse("2026-12-15T10:00:00Z"))));
    }

    @Test
    void aGuestPlaysWithoutAccountAndItsSessionNeverExpires() {
        Session session = Session.ofGuest("token-1", "player-1");

        assertThat(session).isEqualTo(new Session("token-1", Optional.empty(), Optional.of("player-1"), Role.PLAYER, Optional.empty()));
        assertThat(session.isValidAt(Instant.parse("2100-01-01T00:00:00Z"))).isTrue();
    }

    @Test
    void anAccountSessionIsValidUntilItExpires() {
        Session session = Session.ofAccount("token-1", new Account("account-1", "ana", Role.SPECTATOR), Optional.empty(), Instant.parse("2026-12-08T10:00:00Z"));

        assertThat(session.isValidAt(Instant.parse("2026-12-15T09:59:59Z"))).isTrue();
        assertThat(session.isValidAt(Instant.parse("2026-12-15T10:00:00Z"))).isFalse();
    }
}
