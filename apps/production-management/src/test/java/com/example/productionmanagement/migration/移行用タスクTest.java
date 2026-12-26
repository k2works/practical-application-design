package com.example.productionmanagement.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** 移行用タスク（インフラ設計 8.2、10.4）。RDS のマスターと同じく、特権を持たない利用者から始める。 */
class 移行用タスクTest {

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18");
    private static final String パスワードが違う = "28P01";
    private static final String 権限がない = "42501";

    @BeforeAll
    static void 特権を持たないマスターを用意する() {
        CONTAINER.start();
        JdbcTemplate 特権 = new JdbcTemplate(new DriverManagerDataSource(
                CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword()));
        特権.execute("CREATE ROLE prodmgmt_master LOGIN CREATEROLE CREATEDB PASSWORD 'master'");
        特権.execute("CREATE DATABASE prodmgmt OWNER prodmgmt_master");
    }

    @AfterAll
    static void 片付ける() {
        CONTAINER.stop();
    }

    @Test
    void 利用者を作り_表を移行し_何度実行しても同じになる() throws SQLException {
        MigrationTask.run(環境("owner-1", "app-1"), "init");
        MigrationTask.run(環境("owner-1", "app-1"), "migrate");
        MigrationTask.run(環境("owner-1", "app-1"), "init", "migrate");

        JdbcTemplate アプリ = 接続する("prodmgmt_app", "app-1");
        assertThat(アプリ.queryForObject("SELECT count(*) FROM \"部門マスタ\"", Integer.class)).isNotNegative();
        断られる(() -> アプリ.execute("CREATE TABLE 勝手な表 (id INT)"), 権限がない);
        断られる(() -> アプリ.execute("UPDATE \"監査ログデータ\" SET \"利用者ID\" = NULL"), 権限がない);
    }

    @Test
    void パスワードを変えて実行し直すと_新しいものだけが使える() throws SQLException {
        MigrationTask.run(環境("owner-1", "app-1"), "init");
        MigrationTask.run(環境("owner-1", "app-2'\"\\"), "init");

        接続する("prodmgmt_app", "app-2'\"\\").execute("SELECT 1");
        断られる(() -> 接続する("prodmgmt_app", "app-1").execute("SELECT 1"), パスワードが違う);
    }

    @Test
    void 設定が足りないときは_名前を示して何もしない() {
        Map<String, String> 環境 = 環境("owner-1", "app-1");
        環境.remove("PRODMGMT_DB_OWNER_PASSWORD");

        assertThatThrownBy(() -> MigrationTask.run(環境, "init"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PRODMGMT_DB_OWNER_PASSWORD");
    }

    @Test
    void 知らない命令と_命令のない実行を断る() {
        Map<String, String> 環境 = 環境("owner-1", "app-1");

        assertThatThrownBy(() -> MigrationTask.run(環境, "clean")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MigrationTask.run(環境)).isInstanceOf(IllegalArgumentException.class);
    }

    private static Map<String, String> 環境(String 所有者のパスワード, String アプリのパスワード) {
        return new HashMap<>(Map.of(
                "PRODMGMT_DB_URL", url(),
                "PRODMGMT_DB_MASTER_USER", "prodmgmt_master",
                "PRODMGMT_DB_MASTER_PASSWORD", "master",
                "PRODMGMT_DB_OWNER_USER", "prodmgmt_owner",
                "PRODMGMT_DB_OWNER_PASSWORD", 所有者のパスワード,
                "PRODMGMT_DB_USER", "prodmgmt_app",
                "PRODMGMT_DB_PASSWORD", アプリのパスワード));
    }

    private static JdbcTemplate 接続する(String 利用者, String パスワード) {
        return new JdbcTemplate(new DriverManagerDataSource(url(), 利用者, パスワード));
    }

    private static void 断られる(ThrowingCallable 操作, String 理由) {
        assertThatThrownBy(操作).rootCause().hasFieldOrPropertyWithValue("SQLState", 理由);
    }

    private static String url() {
        return CONTAINER.getJdbcUrl().replace("/" + CONTAINER.getDatabaseName(), "/prodmgmt");
    }
}
