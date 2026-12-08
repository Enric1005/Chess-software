package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.UsernameFormat;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.events.GuestCreated;
import software.ulpgc.chess.architecture.model.events.PlayerCreated;
import software.ulpgc.chess.architecture.operations.CreatePlayerOperation;
import software.ulpgc.chess.architecture.operations.support.PlayerEvents;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.infrastructure.adapters.JsonPlayerRequestDeserializer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CreatePlayerOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private static final String id = "3f2a91bc-0000-0000-0000-000000000000";
    private final InMemoryPlayerStore store = new InMemoryPlayerStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final Operation operation = new CreatePlayerOperation(store, new JsonPlayerRequestDeserializer(), Player::username,
            () -> id, new PlayerEvents(publisher, () -> now));

    @Test
    void createsThePlayerOfAnAccount() {
        Operation.Output output = create("{\"username\":\"ana\",\"accountId\":\"account-1\"}");

        assertThat(output).isEqualTo(Operation.Output.created("ana"));
        assertThat(store.find(id)).contains(Player.registered(id, "ana", "account-1"));
        assertThat(publisher.published()).containsExactly(new PlayerCreated(id, "account-1", now));
    }

    @Test
    void createsAGuestWithAGeneratedValidName() {
        Operation.Output output = create("{\"guest\":true}");

        assertThat(output).isEqualTo(Operation.Output.created("invitado_3f2a91bc"));
        assertThat(UsernameFormat.accepts(output.body())).isTrue();
        assertThat(store.find(id)).contains(Player.guest(id));
        assertThat(publisher.published()).containsExactly(new GuestCreated(id, now));
    }

    @Test
    void rejectsAUsernameInUseWithoutPublishing() {
        store.add(Player.registered("other", "Ana", "account-2"));

        Operation.Output output = create("{\"username\":\"ana\",\"accountId\":\"account-1\"}");

        assertThat(output).isEqualTo(Operation.Output.conflict(CreatePlayerOperation.usernameTakenReason));
        assertThat(publisher.published()).isEmpty();
    }

    @Test
    void rejectsAGuestWhoseGeneratedNameIsInUse() {
        store.add(Player.registered("other", "invitado_3f2a91bc", "account-2"));

        assertThat(create("{\"guest\":true}")).isEqualTo(Operation.Output.conflict(CreatePlayerOperation.guestFailedReason));
        assertThat(publisher.published()).isEmpty();
    }

    @Test
    void rejectsAnInvalidUsername() {
        Operation.Output output = create("{\"username\":\"a b\",\"accountId\":\"account-1\"}");

        assertThat(output).isEqualTo(Operation.Output.badRequest(UsernameFormat.reason));
        assertThat(store.find(id)).isEmpty();
        assertThat(publisher.published()).isEmpty();
    }

    @Test
    void rejectsIncompleteOrUnreadableData() {
        Operation.Output invalid = Operation.Output.badRequest(CreatePlayerOperation.invalidRequestReason);

        assertThat(create("{\"username\":\"ana\"}")).isEqualTo(invalid);
        assertThat(create("{\"accountId\":\"account-1\"}")).isEqualTo(invalid);
        assertThat(create("not json")).isEqualTo(invalid);
    }

    private Operation.Output create(String body) {
        return operation.execute(FakeInput.withBody(body));
    }
}
