package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Credentials;

import static org.assertj.core.api.Assertions.assertThat;

class CredentialsTest {

    @Test
    void distinguishesAnEmailFromAUsername() {
        assertThat(new Credentials("ana@example.com", "12345678").usesEmail()).isTrue();
        assertThat(new Credentials("ana", "12345678").usesEmail()).isFalse();
    }
}
