package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.Pbkdf2PasswordHasher;

import static org.assertj.core.api.Assertions.assertThat;

class Pbkdf2PasswordHasherTest {
    private static final String password = "caballo-ñ-8";
    private final PasswordHasher hasher = new Pbkdf2PasswordHasher();

    @Test
    void theSamePasswordMatchesItsHash() {
        assertThat(hasher.matches(password, hasher.hash(password))).isTrue();
    }

    @Test
    void anotherPasswordDoesNotMatch() {
        assertThat(hasher.matches("Caballo-ñ-8", hasher.hash(password))).isFalse();
    }

    @Test
    void twoHashesOfTheSamePasswordAreDifferent() {
        assertThat(hasher.hash(password)).isNotEqualTo(hasher.hash(password));
    }

    @Test
    void theHashDoesNotContainThePassword() {
        assertThat(hasher.hash(password)).doesNotContain(password);
    }

    @Test
    void readsTheIterationsFromTheHash() {
        String hashWithOneIteration = "1:c2FsdA==:Eg+2z/z4syxD5yJSVsT4N6hlSMkszDVICAWYfLcL4Xs=";

        assertThat(hasher.matches("password", hashWithOneIteration)).isTrue();
    }
}
