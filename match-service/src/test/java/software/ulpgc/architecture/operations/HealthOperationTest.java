package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.HealthOperation;
import software.ulpgc.chess.architecture.ports.Operation;

import static org.assertj.core.api.Assertions.assertThat;

class HealthOperationTest {

    @Test
    void answersThatTheServiceIsUp() {
        assertThat(new HealthOperation().execute(FakeInput.empty())).isEqualTo(Operation.Output.ok(HealthOperation.healthy));
    }
}
