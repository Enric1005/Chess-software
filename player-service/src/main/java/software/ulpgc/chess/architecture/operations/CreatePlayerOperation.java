package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.domain.UsernameFormat;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.PlayerRequest;
import software.ulpgc.chess.architecture.operations.support.PlayerEvents;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PlayerRequestDeserializer;
import software.ulpgc.chess.architecture.ports.PlayerSerializer;
import software.ulpgc.chess.architecture.ports.PlayerStore;

import java.util.Optional;

public class CreatePlayerOperation implements Operation {
    public static final String invalidRequestReason = "Faltan datos para crear el jugador";
    public static final String usernameTakenReason = "Ese nombre de usuario ya está en uso";
    public static final String guestFailedReason = "No se pudo entrar como invitado. Inténtalo de nuevo";
    private final PlayerStore store;
    private final PlayerRequestDeserializer deserializer;
    private final PlayerSerializer serializer;
    private final IdGenerator idGenerator;
    private final PlayerEvents events;

    public CreatePlayerOperation(PlayerStore store, PlayerRequestDeserializer deserializer, PlayerSerializer serializer,
                                 IdGenerator idGenerator, PlayerEvents events) {
        this.store = store;
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.idGenerator = idGenerator;
        this.events = events;
    }

    @Override
    public Output execute(Input input) {
        Optional<PlayerRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(invalidRequestReason);
        if (request.get().guest()) return add(Player.guest(idGenerator.generate()), guestFailedReason);
        return register(request.get());
    }

    private Output register(PlayerRequest request) {
        if (request.username().isEmpty() || request.accountId().isEmpty()) return Output.badRequest(invalidRequestReason);
        if (!UsernameFormat.accepts(request.username().get())) return Output.badRequest(UsernameFormat.reason);
        Player player = Player.registered(idGenerator.generate(), request.username().get(), request.accountId().get());
        return add(player, usernameTakenReason);
    }

    private Output add(Player player, String conflictReason) {
        if (!store.add(player)) return Output.conflict(conflictReason);
        events.created(player);
        return Output.created(serializer.serialize(player));
    }
}
