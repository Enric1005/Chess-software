package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.RoomCodeGenerator;
import software.ulpgc.chess.infrastructure.adapters.RandomRoomCodeGenerator;

import static org.assertj.core.api.Assertions.assertThat;

class RandomRoomCodeGeneratorTest {
    private final RoomCodeGenerator generator = new RandomRoomCodeGenerator();

    @Test
    void generatesSixCharactersWithoutAmbiguousOnes() {
        for (int attempt = 0; attempt < 200; attempt++) {
            assertThat(generator.generate()).matches("[ABCDEFGHJKLMNPQRSTUVWXYZ2-9]{6}");
        }
    }

    @Test
    void generatesDifferentCodesEachTime() {
        assertThat(generator.generate()).isNotEqualTo(generator.generate());
    }
}
