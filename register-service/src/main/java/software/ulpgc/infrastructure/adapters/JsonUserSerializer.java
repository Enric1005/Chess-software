package software.ulpgc.infrastructure.adapters;

import software.ulpgc.architecure.model.User;
import software.ulpgc.architecure.ports.UserSerializer;

public class JsonUserSerializer implements UserSerializer {
    @Override
    public String serialize(User user) {
        return "";
    }
}
