package com.example.salesmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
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
        String url = 空のDBを作る(名前);
        migrate(url);
        return url;
    }

    /** 指定した版まで移行した、専用の DB。移行の前の形に行を仕込み、残りの移行を流して確かめる。 */
    public static String 移行前のDB(String 名前, String 版) {
        String url = 空のDBを作る(名前);
        migrate(url, List.of(), 版);
        return url;
    }

    /** 専用の DB に、所有者の権限で SQL を流すための JdbcTemplate。 */
    public static JdbcTemplate 所有者のJdbc(String url) {
        return new JdbcTemplate(new DriverManagerDataSource(url, CONTAINER.getUsername(), CONTAINER.getPassword()));
    }

    private static String 空のDBを作る(String 名前) {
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
        return url;
    }

    public static void migrate() {
        migrate(CONTAINER.getJdbcUrl());
    }

    /** 指定した DB へ、まだ適用していない移行を流す（Flyway の経路）。 */
    static void migrate(String url) {
        migrate(url, List.of());
    }

    /** 指定した DB へ、まだ適用していない移行を流す。追加の場所の移行も、本番と同じ設定で流す。 */
    static void migrate(String url, List<String> 追加の場所) {
        migrate(url, 追加の場所, null);
    }

    /** 指定した版まで（null なら最後まで）、移行を流す。 */
    static void migrate(String url, List<String> 追加の場所, String 最後の版) {
        List<String> 場所 = new ArrayList<>(List.of(
                "classpath:db/migration",
                "classpath:db/vendor/postgresql",
                "classpath:db/callback/postgresql"));
        場所.addAll(追加の場所);
        var 設定 = Flyway.configure()
                .dataSource(url, CONTAINER.getUsername(), CONTAINER.getPassword())
                .locations(場所.toArray(String[]::new))
                .placeholders(Map.of("appUser", APP_USER))
                // 履歴から 1 行を消して流し直すテストが、後から版が足されても壊れないようにする（IT14 レビュー）
                .outOfOrder(true);
        Optional.ofNullable(最後の版).ifPresent(設定::target);
        設定.load().migrate();
    }

    /** 専用の DB（{@link #専用のDB}）で、適用に成功した移行のうち、指定した版の件数。 */
    static int 成功した移行の件数(String url, String 版) {
        try (Connection connection = connectAsOwner(url);
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT COUNT(*) FROM flyway_schema_history WHERE version = ? AND success")) {
            statement.setString(1, 版);
            try (ResultSet 結果 = statement.executeQuery()) {
                if (!結果.next()) {
                    throw new IllegalStateException("件数を数えられませんでした");
                }
                return 結果.getInt(1);
            }
        } catch (SQLException 失敗) {
            throw new IllegalStateException(失敗);
        }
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
