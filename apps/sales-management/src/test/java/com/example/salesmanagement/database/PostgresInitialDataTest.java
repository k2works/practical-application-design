package com.example.salesmanagement.database;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Tag;

/** PostgreSQL に移行して、アプリケーション用の利用者で確かめる。 */
@Tag("postgres")
class PostgresInitialDataTest extends InitialDataContract {

    @Override
    protected Connection connect() throws SQLException {
        return SalesDatabase.connectAsApp();
    }
}
