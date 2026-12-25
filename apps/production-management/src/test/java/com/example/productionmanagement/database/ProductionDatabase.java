package com.example.productionmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import org.flywaydb.core.Flyway;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** テストで共有する使い捨ての DB。所有者が移行し、アプリケーション用の利用者を分ける。 */
public final class ProductionDatabase {

    public static final String APP_USER = "prodmgmt_app";
    public static final String APP_PASSWORD = "prodmgmt_app";

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18")
            .withDatabaseName("prodmgmt")
            .withUsername("prodmgmt_owner")
            .withPassword("prodmgmt_owner")
            .withInitScript("db-local/01_create_app_user.sql");

    static {
        CONTAINER.start();
        migrate();
    }

    private ProductionDatabase() {
    }

    public static void migrate() {
        Flyway.configure()
                .dataSource(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations("classpath:db/migration", "classpath:db/callback")
                .placeholders(Map.of("appUser", APP_USER))
                .load()
                .migrate();
    }

    /** テストで起動するアプリケーションを、アプリケーション用の利用者でつなぐ。 */
    public static void register(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", () -> APP_USER);
        registry.add("spring.datasource.password", () -> APP_PASSWORD);
    }

    public static Connection connectAsApp() throws SQLException {
        return DriverManager.getConnection(CONTAINER.getJdbcUrl(), APP_USER, APP_PASSWORD);
    }

    public static Connection connectAsOwner() throws SQLException {
        return DriverManager.getConnection(
                CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
    }
}
