package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

public record FakeInput(String body) implements Operation.Input {

    public static FakeInput empty() {
        return new FakeInput("");
    }
}
