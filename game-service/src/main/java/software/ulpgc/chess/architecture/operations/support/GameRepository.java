package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Optional;

public class GameRepository {
    private final GameStore store;
    private final GameSerializer serializer;
    private final GameDeserializer deserializer;

    public GameRepository(GameStore store, GameSerializer serializer, GameDeserializer deserializer) {
        this.store = store;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    public Optional<Game> find(String id) {
        Optional<String> json = store.load(id);
        if (json.isEmpty()) return Optional.empty();
        return Optional.of(deserializer.deserialize(json.get()));
    }

    public String save(Game game) {
        String json = serializer.serialize(game);
        store.save(game.id(), json);
        return json;
    }
}
