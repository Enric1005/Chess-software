package software.ulpgc.chess.architecture.operations.support;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.ArrayList;
import java.util.List;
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
        return deserialized(store.load(id));
    }

    public Optional<Game> findByCode(String code) {
        return deserialized(store.loadByCode(code));
    }

    public List<Game> findAll() {
        return deserialized(store.loadAll());
    }

    public List<Game> findIn(GameStatus status) {
        return deserialized(store.loadIn(status));
    }

    public String save(Game game) {
        String json = serializer.serialize(game);
        store.save(game, json);
        return json;
    }

    private Optional<Game> deserialized(Optional<String> json) {
        if (json.isEmpty()) return Optional.empty();
        return Optional.of(deserializer.deserialize(json.get()));
    }

    private List<Game> deserialized(List<String> jsons) {
        List<Game> games = new ArrayList<>();
        for (String json : jsons) {
            games.add(deserializer.deserialize(json));
        }
        return games;
    }
}
