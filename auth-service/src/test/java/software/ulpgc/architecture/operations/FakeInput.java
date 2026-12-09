package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Map;
import java.util.Optional;

public record FakeInput(String body, Map<String, String> pathParams, Map<String, String> headers) implements Operation.Input {

    public static FakeInput empty() {
        return withHeaders(Map.of());
    }

    public static FakeInput withPathParam(String name, String value) {
        return new FakeInput("", Map.of(name, value), Map.of());
    }

    public static FakeInput withHeaders(Map<String, String> headers) {
        return new FakeInput("", Map.of(), headers);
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
