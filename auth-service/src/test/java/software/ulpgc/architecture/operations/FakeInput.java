package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Map;

public record FakeInput(String body, Map<String, String> pathParams) implements Operation.Input {

    public static FakeInput empty() {
        return new FakeInput("", Map.of());
    }

    public static FakeInput withPathParam(String name, String value) {
        return new FakeInput("", Map.of(name, value));
    }

    @Override
    public String pathParam(String name) {
        return pathParams.get(name);
    }
}
