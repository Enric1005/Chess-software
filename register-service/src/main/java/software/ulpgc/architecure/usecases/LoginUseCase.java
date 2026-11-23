package software.ulpgc.architecure.usecases;

import software.ulpgc.architecure.UseCase;
import software.ulpgc.architecure.ports.ErrorDialog;
import software.ulpgc.architecure.ports.LoginDialog;
import software.ulpgc.architecure.ports.SessionHandler;

public class LoginUseCase implements UseCase {
    private final LoginDialog input;
    private final SessionHandler sessionHandler;
    private final ErrorDialog output;

    public LoginUseCase(LoginDialog input, SessionHandler sessionHandler, ErrorDialog output) {
        this.input = input;
        this.sessionHandler = sessionHandler;
        this.output = output;
    }

    @Override
    public void execute() {
        if (sessionHandler.checkUser(input.username(), input.password())) {

        }
        else {
            output.show("El usuario no existe");
        }
    }
}
