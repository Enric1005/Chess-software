package software.ulpgc.infrastructure.adapters;

import software.ulpgc.architecure.ports.LoginDialog;

public class WebLoginDialog implements LoginDialog {
    @Override
    public String username() {
        return "";
    }

    @Override
    public String password() {
        return "";
    }
}
