package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.UsernameFormat;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UsernameFormatTest {

    @Test
    void acceptsLettersNumbersAndUnderscores() {
        assertThat(List.of("ana", "Ana_2005", "___", "12345678901234567890")).allMatch(UsernameFormat::accepts);
    }

    @Test
    void rejectsOtherLengthsAndCharacters() {
        assertThat(List.of("", "an", "123456789012345678901", "ana maria", "ana-maria", "josé", "ana\n")).noneMatch(UsernameFormat::accepts);
    }
}
