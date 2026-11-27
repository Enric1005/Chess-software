package software.ulpgc.chess.architecture.ports;

import java.util.Optional;

public interface Operation {
    Output execute(Input input);

    interface Input {
        String body();

        String pathParam(String name);

        Optional<String> header(String name);
    }

    record Output(int status, String body) {
    }
}
