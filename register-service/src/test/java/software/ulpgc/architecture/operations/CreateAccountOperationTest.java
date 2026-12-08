package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.model.Registrations;
import software.ulpgc.chess.architecture.domain.RegistrationValidator;
import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.PersonalData;
import software.ulpgc.chess.architecture.model.Registration;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.model.UsernameStatus;
import software.ulpgc.chess.architecture.model.events.AccountCreated;
import software.ulpgc.chess.architecture.operations.CreateAccountOperation;
import software.ulpgc.chess.architecture.operations.support.AccountEvents;
import software.ulpgc.chess.architecture.operations.support.AccountRegistry;
import software.ulpgc.chess.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateAccountOperationTest {
    private static final Instant now = Instant.parse("2026-12-08T10:00:00Z");
    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final FakePlayerDirectory players = new FakePlayerDirectory(UsernameStatus.AVAILABLE, true);

    @Test
    void createsAPlayerAccountWithItsPlayer() {
        Operation.Output output = register(Optional.of(Registrations.valid()), players);

        assertThat(output).isEqualTo(Operation.Output.created("account-1"));
        assertThat(store.findByUsername("ana")).contains(Registrations.valid().toAccount("account-1", "hash of 12345678"));
        assertThat(players.created()).isEqualTo(Map.of("ana", "account-1"));
        assertThat(publisher.published()).containsExactly(new AccountCreated("account-1", Role.PLAYER, now));
    }

    @Test
    void createsASpectatorAccountWithoutPlayer() {
        Operation.Output output = register(Optional.of(Registrations.of(Role.SPECTATOR)), players);

        assertThat(output).isEqualTo(Operation.Output.created("account-1"));
        assertThat(players.created()).isEmpty();
        assertThat(publisher.published()).containsExactly(new AccountCreated("account-1", Role.SPECTATOR, now));
    }

    @Test
    void rejectsUnreadableData() {
        assertRejected(register(Optional.empty(), players), Operation.Output.badRequest(CreateAccountOperation.unreadableReason));
    }

    @Test
    void rejectsInvalidDataWithTheReasonOfTheRule() {
        Registration shortPassword = new Registration("Ana", "Pérez", Optional.of(LocalDate.of(2005, 3, 27)), "ana@example.com", "ana", "123", Optional.of(Role.PLAYER));

        assertRejected(register(Optional.of(shortPassword), players), Operation.Output.badRequest("La contraseña debe tener al menos 8 caracteres"));
    }

    @Test
    void rejectsAnEmailInUse() {
        store.add(new Account("other", personalDataWith("ANA@example.com"), "other", "hash", Role.PLAYER));

        assertRejected(register(Optional.of(Registrations.valid()), players), Operation.Output.conflict(CreateAccountOperation.emailTakenReason));
    }

    @Test
    void rejectsAUsernameInUseByAnotherAccount() {
        store.add(new Account("other", personalDataWith("other@example.com"), "Ana", "hash", Role.SPECTATOR));

        assertRejected(register(Optional.of(Registrations.valid()), players), Operation.Output.conflict(CreateAccountOperation.usernameTakenReason));
    }

    @Test
    void rejectsAUsernameInUseByAPlayerAlsoForSpectators() {
        FakePlayerDirectory taken = new FakePlayerDirectory(UsernameStatus.TAKEN, false);

        assertRejected(register(Optional.of(Registrations.of(Role.SPECTATOR)), taken), Operation.Output.conflict(CreateAccountOperation.usernameTakenReason));
    }

    @Test
    void doesNotRegisterWhenThePlayersDoNotAnswer() {
        FakePlayerDirectory silent = new FakePlayerDirectory(UsernameStatus.UNKNOWN, false);

        assertRejected(register(Optional.of(Registrations.valid()), silent), Operation.Output.unavailable(CreateAccountOperation.unavailableReason));
        assertThat(store.findByUsername("ana")).isEmpty();
    }

    @Test
    void doesNotKeepTheAccountWhenItsPlayerCannotBeCreated() {
        FakePlayerDirectory failing = new FakePlayerDirectory(UsernameStatus.AVAILABLE, false);

        assertRejected(register(Optional.of(Registrations.valid()), failing), Operation.Output.unavailable(CreateAccountOperation.unavailableReason));
        assertThat(store.findByUsername("ana")).isEmpty();
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(publisher.published()).isEmpty();
    }

    private Operation.Output register(Optional<Registration> registration, FakePlayerDirectory directory) {
        Operation operation = new CreateAccountOperation(body -> registration, new RegistrationValidator(() -> now),
                new AccountRegistry(store, directory), new FakePasswordHasher(), () -> "account-1",
                new AccountEvents(publisher, () -> now), Account::id);
        return operation.execute(FakeInput.empty());
    }

    private static PersonalData personalDataWith(String email) {
        return new PersonalData("Otra", "Persona", LocalDate.of(2000, 1, 1), email);
    }
}
