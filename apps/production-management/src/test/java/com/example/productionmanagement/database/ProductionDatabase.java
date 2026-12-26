package com.example.productionmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.stream.Stream;
import org.flywaydb.core.Flyway;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** テストで共有する使い捨ての DB。所有者が移行し、アプリケーション用の利用者を分ける。 */
public final class ProductionDatabase {

    public static final String APP_USER = "prodmgmt_app";
    public static final String APP_PASSWORD = "prodmgmt_app";
    /** 使い捨ての DB の管理者（admin）のパスワード。DB を共有するため、どのテストでも同じ値にする。 */
    public static final String ADMIN_PASSWORD = "local-admin-only";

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

    /** 手元の起動のように、テスト以外で使うデータも入れるときは、その場所を足す。 */
    public static void migrate(String... 足す場所) {
        String[] 場所 = Stream.concat(Stream.of("classpath:db/migration", "classpath:db/callback"), Stream.of(足す場所))
                .toArray(String[]::new);
        Flyway.configure()
                .dataSource(CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations(場所)
                .placeholders(Map.of("appUser", APP_USER))
                .load()
                .migrate();
    }

    /** テストで起動するアプリケーションを、アプリケーション用の利用者でつなぐ。 */
    public static void register(DynamicPropertyRegistry registry) {
        properties().forEach((name, value) -> registry.add(name, () -> value));
    }

    public static Map<String, String> properties() {
        return Map.of(
                "spring.datasource.url", CONTAINER.getJdbcUrl(),
                "spring.datasource.username", APP_USER,
                "spring.datasource.password", APP_PASSWORD,
                // テストクラスごとの接続プールが残るので、小さくして、DB の接続数の上限に収める。
                "spring.datasource.hikari.maximum-pool-size", "4",
                "spring.datasource.hikari.minimum-idle", "0",
                "spring.datasource.hikari.idle-timeout", "10000",
                "prodmgmt.initial-password.admin", ADMIN_PASSWORD,
                // 管理者は、どのテストでも最初から画面を使えるようにする。
                "prodmgmt.initial-password.temporary", "false");
    }

    public static Connection connectAsApp() throws SQLException {
        return DriverManager.getConnection(CONTAINER.getJdbcUrl(), APP_USER, APP_PASSWORD);
    }

    public static Connection connectAsOwner() throws SQLException {
        return DriverManager.getConnection(
                CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
    }
}
