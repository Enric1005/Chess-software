package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Room;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RoomTest {
    @Test
    void isPrivateOnlyWhenItHasACode() {
        assertThat(Room.unnamedPublic().isPrivate()).isFalse();
        assertThat(new Room(Optional.of("Sala de Ana"), Optional.empty()).isPrivate()).isFalse();
        assertThat(new Room(Optional.empty(), Optional.of("K7P2QX")).isPrivate()).isTrue();
    }
}
