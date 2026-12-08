package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.domain.RegistrationValidator;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.operations.support.AccountEvents;
import software.ulpgc.chess.architecture.operations.support.AccountRegistry;
import software.ulpgc.chess.architecture.ports.AccountSerializer;
import software.ulpgc.chess.architecture.ports.IdGenerator;
import software.ulpgc.chess.architecture.ports.Operation;
import software.ulpgc.chess.architecture.ports.PasswordHasher;
import software.ulpgc.chess.architecture.ports.RegistrationDeserializer;

import java.util.Optional;

public class CreateAccountOperation implements Operation {
    public static final String unreadableReason = "Revisa los datos del registro";
    public static final String emailTakenReason = "Ya hay una cuenta con ese correo electrónico";
    public static final String usernameTakenReason = "Ese nombre de usuario ya está en uso";
    public static final String unavailableReason = "No se ha podido completar el registro. Inténtalo de nuevo en unos minutos";
    private final RegistrationDeserializer deserializer;
    private final RegistrationValidator validator;
    private final AccountRegistry accounts;
    private final PasswordHasher hasher;
    private final IdGenerator idGenerator;
    private final AccountEvents events;
    private final AccountSerializer serializer;

    public CreateAccountOperation(RegistrationDeserializer deserializer, RegistrationValidator validator, AccountRegistry accounts,
                                  PasswordHasher hasher, IdGenerator idGenerator, AccountEvents events, AccountSerializer serializer) {
        this.deserializer = deserializer;
        this.validator = validator;
        this.accounts = accounts;
        this.hasher = hasher;
        this.idGenerator = idGenerator;
        this.events = events;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Registration> registration = deserializer.deserialize(input.body());
        if (registration.isEmpty()) return Output.badRequest(unreadableReason);
        Optional<String> violation = validator.firstViolation(registration.get());
        if (violation.isPresent()) return Output.badRequest(violation.get());
        return registerIfFree(registration.get());
    }

    private Output registerIfFree(Registration registration) {
        if (accounts.isEmailTaken(registration)) return Output.conflict(emailTakenReason);
        UsernameStatus status = accounts.usernameStatus(registration);
        if (status == UsernameStatus.TAKEN) return Output.conflict(usernameTakenReason);
        if (status == UsernameStatus.UNKNOWN) return Output.unavailable(unavailableReason);
        return register(registration.toAccount(idGenerator.generate(), hasher.hash(registration.password())));
    }

    private Output register(Account account) {
        if (!accounts.add(account)) return Output.unavailable(unavailableReason);
        events.created(account);
        return Output.created(serializer.serialize(account));
    }
}
