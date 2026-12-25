package com.example.accounting.database;

import com.example.accounting.testsupport.記録の初期化;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** テストで共有する使い捨ての DB。所有者が移行し、アプリケーション用の利用者を分ける。 */
public final class AccountingDatabase {

    public static final String APP_USER = "accounting_app";
    public static final String APP_PASSWORD = "accounting_app";

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18")
            .withDatabaseName("accounting")
            .withUsername("accounting_owner")
            .withPassword("accounting_owner")
            .withInitScript("db-local/01_create_app_user.sql");

    static {
        CONTAINER.start();
        migrate();
    }

    private AccountingDatabase() {
    }

    public static void migrate() {
        Flyway.configure()
                .dataSource(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations("classpath:db/migration",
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

    /**
     * 移行の直後の記録に戻す。アプリケーション用の利用者は会計期間を削除できないので、所有者で行う。
     * 確定した仕訳は DELETE できないため、テストの後片付けに限って TRUNCATE を使う。
     */
    public static void 記録を戻す() throws SQLException {
        try (Connection owner = connectAsOwner()) {
            JdbcTemplate jdbcTemplate = new JdbcTemplate(new SingleConnectionDataSource(owner, true));
            jdbcTemplate.execute("TRUNCATE \"仕訳\" CASCADE");
            記録の初期化.戻す(jdbcTemplate);
        }
    }
}
