package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.infrastructure.adapters.UuidIdGenerator;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UuidIdGeneratorTest {
    private final IdGenerator generator = new UuidIdGenerator();

    @Test
    void generatesValidUuids() {
        String id = generator.generate();

        assertThat(UUID.fromString(id).toString()).isEqualTo(id);
    }

    @Test
    void generatesDifferentIdsEachTime() {
        assertThat(generator.generate()).isNotEqualTo(generator.generate());
    }
}
