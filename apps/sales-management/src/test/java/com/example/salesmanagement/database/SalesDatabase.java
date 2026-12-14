package com.example.salesmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import org.flywaydb.core.Flyway;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** テストで共有する使い捨ての DB。所有者が移行し、アプリケーション用の利用者を分ける。 */
public final class SalesDatabase {

    public static final String APP_USER = "sales_app";
    public static final String APP_PASSWORD = "sales_app";

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18")
            .withDatabaseName("sales")
            .withUsername("sales_owner")
            .withPassword("sales_owner")
            .withInitScript("db-local/01_create_app_user.sql");

    static {
        CONTAINER.start();
        migrate();
    }

    private SalesDatabase() {
    }

    public static void migrate() {
        Flyway.configure()
                .dataSource(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations(
                        "classpath:db/migration",
                        "classpath:db/vendor/postgresql",
                        "classpath:db/callback/postgresql")
                .placeholders(Map.of("appUser", APP_USER))
                .load()
                .migrate();
    }

    public static String jdbcUrl() {
        return CONTAINER.getJdbcUrl();
    }

    public static Connection connectAsApp() throws SQLException {
        return DriverManager.getConnection(CONTAINER.getJdbcUrl(), APP_USER, APP_PASSWORD);
    }

    public static Connection connectAsOwner() throws SQLException {
        return DriverManager.getConnection(
                CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
    }
}
