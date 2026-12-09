package software.ulpgc.chess.architecture.ports;

public interface Operation {
    Output execute(Input input);

    interface Input {
        String body();

        String pathParam(String name);
    }

    record Output(int status, String body) {
        private static final int ok = 200;
        private static final int created = 201;
        private static final int noContent = 204;
        private static final int badRequest = 400;
        private static final int unauthorized = 401;
        private static final int unavailable = 503;

        public static Output ok(String body) {
            return new Output(ok, body);
        }

        public static Output created(String body) {
            return new Output(created, body);
        }

        public static Output noContent() {
            return new Output(noContent, "");
        }

        public static Output badRequest(String reason) {
            return new Output(badRequest, reason);
        }

        public static Output unauthorized(String reason) {
            return new Output(unauthorized, reason);
        }

        public static Output unavailable(String reason) {
            return new Output(unavailable, reason);
        }

        public boolean isSuccessful() {
            return status < badRequest;
        }
    }
}
