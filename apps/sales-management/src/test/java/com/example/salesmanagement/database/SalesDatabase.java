package com.example.salesmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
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
            .withInitScript("db-local/01_create_app_user.sql")
            // テストの DB ごとに Spring のコンテキストが接続の組（既定 10 本）を持つ。増えても足りるようにする。
            .withCommand("postgres", "-c", "max_connections=400");

    static {
        CONTAINER.start();
        migrate();
    }

    private SalesDatabase() {
    }

    /** 利用者を増やすテストが、初期データを確かめるテストに影響しないように、DB を分ける。 */
    public static String 専用のDB(String 名前) {
        try (Connection connection = connectAsOwner(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + 名前);
        } catch (SQLException 失敗) {
            throw new IllegalStateException(失敗);
        }
        String url = CONTAINER.getJdbcUrl().replace("/sales?", "/" + 名前 + "?");
        try (Connection connection = DriverManager.getConnection(
                        url, CONTAINER.getUsername(), CONTAINER.getPassword());
                Statement statement = connection.createStatement()) {
            statement.execute("GRANT USAGE ON SCHEMA public TO " + APP_USER);
        } catch (SQLException 失敗) {
            throw new IllegalStateException(失敗);
        }
        migrate(url);
        return url;
    }

    public static void migrate() {
        migrate(CONTAINER.getJdbcUrl());
    }

    /** 指定した DB へ、まだ適用していない移行を流す（Flyway の経路）。 */
    static void migrate(String url) {
        Flyway.configure()
                .dataSource(url, CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations(
                        "classpath:db/migration",
                        "classpath:db/vendor/postgresql",
                        "classpath:db/callback/postgresql")
                .placeholders(Map.of("appUser", APP_USER))
                // 履歴から 1 行を消して流し直すテストが、後から版が足されても壊れないようにする（IT14 レビュー）\n                .outOfOrder(true)
                .load()
                .migrate();
    }

    public static String jdbcUrl() {
        return CONTAINER.getJdbcUrl();
    }

    public static Connection connectAsApp() throws SQLException {
        return DriverManager.getConnection(CONTAINER.getJdbcUrl(), APP_USER, APP_PASSWORD);
    }

    /** 専用の DB（{@link #専用のDB}）に、所有者でつなぐ。 */
    public static Connection connectAsOwner(String url) throws SQLException {
        return DriverManager.getConnection(url, CONTAINER.getUsername(), CONTAINER.getPassword());
    }

    public static Connection connectAsOwner() throws SQLException {
        return DriverManager.getConnection(
                CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
    }
}
