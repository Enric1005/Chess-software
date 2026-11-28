package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.ports.Operation;

import java.util.Map;
import java.util.Optional;

public record FakeInput(String body, Map<String, String> pathParams, Map<String, String> queryParams,
                        Map<String, String> headers) implements Operation.Input {

    public static FakeInput empty() {
        return new FakeInput("", Map.of(), Map.of(), Map.of());
    }

    public static FakeInput withPathParam(String name, String value) {
        return new FakeInput("", Map.of(name, value), Map.of(), Map.of());
    }

    public static FakeInput withQueryParam(String name, String value) {
        return new FakeInput("", Map.of(), Map.of(name, value), Map.of());
    }

    public static FakeInput withHeader(String name, String value) {
        return new FakeInput("", Map.of(), Map.of(), Map.of(name, value));
    }

    public static FakeInput forGame(String gameId, String playerId, String body) {
        return new FakeInput(body, Map.of("id", gameId), Map.of(), Map.of("X-Player-Id", playerId));
    }

    @Override
    public String pathParam(String name) {
        return pathParams.get(name);
    }

    @Override
    public Optional<String> queryParam(String name) {
        return Optional.ofNullable(queryParams.get(name));
    }

    @Override
    public Optional<String> header(String name) {
        return Optional.ofNullable(headers.get(name));
    }
}
