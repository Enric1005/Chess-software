package software.ulpgc.architecure.ports;

import software.ulpgc.architecure.model.User;

public interface UserSerializer {
    String serialize(User user);
}
