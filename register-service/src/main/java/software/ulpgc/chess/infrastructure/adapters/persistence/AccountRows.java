package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.PersonalData;
import software.ulpgc.chess.architecture.model.Role;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

final class AccountRows {

    private AccountRows() {
    }

    static Account read(ResultSet row) throws SQLException {
        return new Account(
                row.getString("account_id"),
                personalDataIn(row),
                row.getString("username"),
                row.getString("password_hash"),
                Role.valueOf(row.getString("role")));
    }

    private static PersonalData personalDataIn(ResultSet row) throws SQLException {
        return new PersonalData(
                row.getString("first_name"),
                row.getString("last_name"),
                row.getObject("birth_date", LocalDate.class),
                row.getString("email"));
    }

    static Object[] valuesOf(Account account) {
        PersonalData personalData = account.personalData();
        return new Object[]{
                account.id(),
                personalData.firstName(),
                personalData.lastName(),
                personalData.birthDate(),
                personalData.email(),
                account.username(),
                account.passwordHash(),
                account.role().name()};
    }
}
