package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.UpdateGameOperation;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateGameOperationTest {

    @Test
    void isNotAvailableYet() {
        assertThat(new UpdateGameOperation().execute(FakeInput.empty()).status()).isEqualTo(501);
    }
}
