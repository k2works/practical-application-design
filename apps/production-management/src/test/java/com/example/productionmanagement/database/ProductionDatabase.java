package com.example.productionmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** テストで共有する使い捨ての DB。所有者が移行し、アプリケーション用の利用者を分ける。 */
public final class ProductionDatabase {

    public static final String APP_USER = "prodmgmt_app";
    public static final String APP_PASSWORD = "prodmgmt_app";
    /** 使い捨ての DB の管理者（admin）のパスワード。DB を共有するため、どのテストでも同じ値にする。 */
    public static final String ADMIN_PASSWORD = "local-admin-only";

    /** 業務の役割をすべて兼ねる利用者。画面を続けて使う E2E で使う。パスワードは管理者と同じ。 */
    public static final String 業務の利用者 = "e2e-operator";

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18")
            .withDatabaseName("prodmgmt")
            .withUsername("prodmgmt_owner")
            .withPassword("prodmgmt_owner")
            .withInitScript("db-local/01_create_app_user.sql");

    static {
        CONTAINER.start();
        migrate();
        業務の利用者を用意する();
    }

    private ProductionDatabase() {
    }

    /** 手元の起動のように、テスト以外で使うデータも入れるときは、その場所を足す。 */
    public static void migrate(String... 足す場所) {
        移行する(CONTAINER.getJdbcUrl(), 足す場所);
    }

    private static void 移行する(String url, String... 足す場所) {
        String[] 場所 = Stream.concat(Stream.of("classpath:db/migration", "classpath:db/callback"), Stream.of(足す場所))
                .toArray(String[]::new);
        Flyway.configure()
                .dataSource(url, CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations(場所)
                .placeholders(Map.of("appUser", APP_USER))
                .load()
                .migrate();
    }

    /** デモのデータを入れた DB を、共有の DB とは別に作り、接続の設定を返す。 */
    public static Map<String, String> デモの設定(String 名前) {
        DriverManagerDataSource 所有者 = new DriverManagerDataSource(
                CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
        new JdbcTemplate(所有者).execute("CREATE DATABASE " + 名前);
        移行する(url(名前), "classpath:db/seed/demo");
        Map<String, String> 設定 = new HashMap<>(properties());
        設定.put("spring.datasource.url", url(名前));
        return 設定;
    }

    public static Connection connectAsOwner(String 名前) throws SQLException {
        return DriverManager.getConnection(url(名前), CONTAINER.getUsername(), CONTAINER.getPassword());
    }

    private static String url(String 名前) {
        return CONTAINER.getJdbcUrl().replace("/" + CONTAINER.getDatabaseName(), "/" + 名前);
    }

    private static void 業務の利用者を用意する() {
        try (Connection 接続 = connectAsOwner();
                PreparedStatement 利用者 = 接続.prepareStatement("""
                        INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ",
                            "仮パスワード", "作成者", "更新者")
                        VALUES (?, '業務の利用者', '100', '{noop}' || ?, FALSE, 'test', 'test')""");
                PreparedStatement 役割 = 接続.prepareStatement("""
                        INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
                        SELECT "利用者ID", 役割, 'test', 'test'
                        FROM "利用者マスタ" CROSS JOIN unnest(enum_range(NULL::"役割")) AS 役割
                        WHERE "ログインID" = ? AND 役割 <> '管理者'""")) {
            利用者.setString(1, 業務の利用者);
            利用者.setString(2, ADMIN_PASSWORD);
            利用者.executeUpdate();
            役割.setString(1, 業務の利用者);
            役割.executeUpdate();
        } catch (SQLException 例外) {
            throw new IllegalStateException("業務の利用者を用意できません", 例外);
        }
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
