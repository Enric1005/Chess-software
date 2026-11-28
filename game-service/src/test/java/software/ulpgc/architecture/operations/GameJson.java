package software.ulpgc.architecture.operations;

import software.ulpgc.chess.architecture.operations.support.GameRepository;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonGameSerializer;

public final class GameJson {

    private GameJson() {
    }

    public static GameSerializer serializer() {
        return new JsonGameSerializer(new FenPositionSerializer());
    }

    public static GameRepository repository(GameStore store) {
        return new GameRepository(store, serializer(), deserializer());
    }

    public static GameDeserializer deserializer() {
        return new JsonGameDeserializer(new FenPositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()));
    }
}
