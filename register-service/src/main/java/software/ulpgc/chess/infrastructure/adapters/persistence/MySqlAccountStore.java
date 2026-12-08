package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Account;
import software.ulpgc.chess.architecture.ports.AccountStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    private static final String selectById = "SELECT * FROM accounts WHERE account_id = ?";
    private static final String selectByUsername = "SELECT * FROM accounts WHERE username = ?";
    private static final String selectByEmail = "SELECT * FROM accounts WHERE email = ?";
    private static final String insert = """
            INSERT IGNORE INTO accounts (account_id, first_name, last_name, birth_date, email, username, password_hash, role)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String delete = "DELETE FROM accounts WHERE account_id = ?";

    private final MySqlDatabase database;

    public MySqlAccountStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlAccountStore createTableIfMissing() {
        database.run(connection -> connection.prepareStatement(createTable).execute());
        return this;
    }

    @Override
    public Optional<Account> find(String id) {
        return database.run(connection -> accountFrom(connection, selectById, id));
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
        return database.run(connection -> statement(connection, insert, AccountRows.valuesOf(account)).executeUpdate()) > 0;
    }

    @Override
    public void remove(String id) {
        database.run(connection -> statement(connection, delete, id).executeUpdate());
    }

    private Optional<Account> accountFrom(Connection connection, String sql, String value) throws SQLException {
        ResultSet rows = statement(connection, sql, value).executeQuery();
        if (!rows.next()) return Optional.empty();
        return Optional.of(AccountRows.read(rows));
    }

    private PreparedStatement statement(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < values.length; index++) {
            statement.setObject(index + 1, values[index]);
        }
        return statement;
    }
}
