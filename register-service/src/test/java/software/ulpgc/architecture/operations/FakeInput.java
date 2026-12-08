package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Map;
import java.util.Optional;

public record FakeInput(String body, Map<String, String> pathParams, Map<String, String> headers) implements Operation.Input {

    public static FakeInput empty() {
        return new FakeInput("", Map.of(), Map.of());
    }

    public static FakeInput withPathParam(String name, String value) {
        return new FakeInput("", Map.of(name, value), Map.of());
    }

    public FakeInput andHeader(String name, String value) {
        return new FakeInput(body, pathParams, Map.of(name, value));
    }

    @Override
    public String pathParam(String name) {
        return pathParams.get(name);
    }

    @Override
    public Optional<String> header(String name) {
        return Optional.ofNullable(headers.get(name));
    }
}
