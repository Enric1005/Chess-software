package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.model.PersonalData;
import software.ulpgc.chess.architecture.model.Role;
import software.ulpgc.chess.architecture.ports.AccountStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class MySqlAccountStore implements AccountStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS accounts (
                account_id VARCHAR(64) PRIMARY KEY,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                birth_date DATE NOT NULL,
                email VARCHAR(254) NOT NULL UNIQUE,
                username VARCHAR(20) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                role VARCHAR(16) NOT NULL)""";
    private static final String selectByUsername = "SELECT * FROM accounts WHERE username = ?";
    private static final String selectByEmail = "SELECT * FROM accounts WHERE email = ?";
    private static final String insert = """
            INSERT IGNORE INTO accounts (account_id, first_name, last_name, birth_date, email, username, password_hash, role)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";

    private final MySqlDatabase database;

    public MySqlAccountStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlAccountStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createTable).execute());
        return this;
    }

    @Override
    public Optional<Account> findByUsername(String username) {
        return database.run(connection -> accountFrom(connection, selectByUsername, username));
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return database.run(connection -> accountFrom(connection, selectByEmail, email));
    }

    @Override
    public boolean add(Account account) {
        return database.run(connection -> insert(connection, account)) > 0;
    }

    private Optional<Account> accountFrom(Connection connection, String sql, String value) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, value);
        ResultSet rows = statement.executeQuery();
        if (!rows.next()) return Optional.empty();
        return Optional.of(accountIn(rows));
    }

    private Account accountIn(ResultSet row) throws SQLException {
        return new Account(
                row.getString("account_id"),
                personalDataIn(row),
                row.getString("username"),
                row.getString("password_hash"),
                Role.valueOf(row.getString("role")));
    }

    private PersonalData personalDataIn(ResultSet row) throws SQLException {
        return new PersonalData(
                row.getString("first_name"),
                row.getString("last_name"),
                row.getObject("birth_date", LocalDate.class),
                row.getString("email"));
    }

    private int insert(Connection connection, Account account) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(insert);
        statement.setString(1, account.id());
        statement.setString(2, account.personalData().firstName());
        statement.setString(3, account.personalData().lastName());
        statement.setObject(4, account.personalData().birthDate());
        statement.setString(5, account.personalData().email());
        statement.setString(6, account.username());
        statement.setString(7, account.passwordHash());
        statement.setString(8, account.role().name());
        return statement.executeUpdate();
    }
}
