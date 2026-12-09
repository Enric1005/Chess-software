package software.ulpgc.chess.architecture.ports;

import java.util.Map;
import java.util.Optional;

public interface Operation {
    Output execute(Input input);

    interface Input {
        String body();

        String pathParam(String name);

        Optional<String> header(String name);
    }

    record Output(int status, String body, Map<String, String> headers) {
        private static final int ok = 200;
        private static final int created = 201;
        private static final int noContent = 204;
        private static final int badRequest = 400;
        private static final int unauthorized = 401;
        private static final int forbidden = 403;
        private static final int unavailable = 503;

        public Output {
            headers = Map.copyOf(headers);
        }

        public static Output ok(String body) {
            return new Output(ok, body, Map.of());
        }

        public static Output created(String body) {
            return new Output(created, body, Map.of());
        }

        public static Output noContent() {
            return noContent(Map.of());
        }

        public static Output noContent(Map<String, String> headers) {
            return new Output(noContent, "", headers);
        }

        public static Output badRequest(String reason) {
            return new Output(badRequest, reason, Map.of());
        }

        public static Output unauthorized(String reason) {
            return new Output(unauthorized, reason, Map.of());
        }

        public static Output forbidden(String reason) {
            return new Output(forbidden, reason, Map.of());
        }

        public static Output unavailable(String reason) {
            return new Output(unavailable, reason, Map.of());
        }

        public boolean isSuccessful() {
            return status < badRequest;
        }
    }
}
