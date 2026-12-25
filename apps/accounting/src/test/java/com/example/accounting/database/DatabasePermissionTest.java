package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** アプリケーション用の利用者の権限（データモデル 7.5）。 */
@Tag("postgres")
class DatabasePermissionTest {

    private static final String INSUFFICIENT_PRIVILEGE = "42501";

    @AfterEach
    void 見本の表を消す() throws SQLException {
        所有者で実行する("DROP TABLE IF EXISTS \"見本_印なし\", \"見本_削除なし\"");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "UPDATE \"変更ログ\" SET \"操作者\" = 'x'",
        "DELETE FROM \"変更ログ\"",
        "TRUNCATE \"変更ログ\""
    })
    void 追記のみの表は更新も削除もできない(String sql) {
        権限がない(sql);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "CREATE TABLE \"勝手な表\" (\"ID\" integer)",
        "ALTER TABLE \"変更ログ\" ADD COLUMN \"勝手な列\" integer",
        "DROP TABLE \"変更ログ\"",
        "DELETE FROM flyway_schema_history"
    })
    void スキーマの変更はできない(String sql) {
        権限がない(sql);
    }

    @Test
    void 移行を繰り返しても権限は変わらない() {
        AccountingDatabase.migrate();

        権限がない("DELETE FROM \"変更ログ\"");
    }

    /** 印のない表と [no-delete] の表は、本物の表ができるまで見本で確かめる。 */
    @Test
    void 印に応じて更新と削除の権限が分かれる() throws SQLException {
        所有者で実行する("""
                CREATE TABLE "見本_印なし" ("ID" integer);
                CREATE TABLE "見本_削除なし" ("ID" integer);
                COMMENT ON TABLE "見本_削除なし" IS '見本 [no-delete]'""");
        AccountingDatabase.migrate();

        アプリで実行する("UPDATE \"見本_印なし\" SET \"ID\" = 1");
        アプリで実行する("DELETE FROM \"見本_印なし\"");
        アプリで実行する("UPDATE \"見本_削除なし\" SET \"ID\" = 1");
        権限がない("DELETE FROM \"見本_削除なし\"");
    }

    /** 表を足したら、設計の一覧（データモデル 7.5）に合わせてここに足す。 */
    @Test
    void 表の権限の印が設計の一覧と一致する() throws SQLException {
        assertThat(表ごとの印()).containsExactlyInAnyOrderEntriesOf(Map.of("変更ログ", "[append-only]"));
    }

    private Map<String, String> 表ごとの印() throws SQLException {
        Map<String, String> marks = new LinkedHashMap<>();
        try (Connection connection = AccountingDatabase.connectAsOwner();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("""
                        SELECT c.relname,
                               coalesce(substring(obj_description(c.oid) from '\\[[a-z-]+\\]$'), '')
                        FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
                        WHERE n.nspname = 'public' AND c.relkind = 'r' AND c.relname <> 'flyway_schema_history'""")) {
            while (rows.next()) {
                marks.put(rows.getString(1), rows.getString(2));
            }
        }
        return marks;
    }

    private void 権限がない(String sql) {
        assertThatThrownBy(() -> アプリで実行する(sql))
                .isInstanceOfSatisfying(SQLException.class,
                        e -> assertThat(e.getSQLState()).isEqualTo(INSUFFICIENT_PRIVILEGE));
    }

    private void アプリで実行する(String sql) throws SQLException {
        try (Connection connection = AccountingDatabase.connectAsApp()) {
            実行する(connection, sql);
        }
    }

    private void 所有者で実行する(String sql) throws SQLException {
        try (Connection connection = AccountingDatabase.connectAsOwner()) {
            実行する(connection, sql);
        }
    }

    private void 実行する(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
