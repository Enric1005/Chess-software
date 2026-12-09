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
}
