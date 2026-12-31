package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** アプリケーション用の利用者の権限（データモデル 7.5）。 */
@Tag("postgres")
class DatabasePermissionTest {

    private static final String INSUFFICIENT_PRIVILEGE = "42501";
    private static final String APPEND_ONLY = "[append-only]";
    private static final String NO_DELETE = "[no-delete]";

    @ParameterizedTest
    @ValueSource(strings = {
        "UPDATE \"変更ログ\" SET \"操作者\" = 'x'",
        "DELETE FROM \"変更ログ\"",
        "TRUNCATE \"変更ログ\"",
        "UPDATE \"監査ログデータ\" SET \"備考\" = 'x'",
        "DELETE FROM \"監査ログデータ\"",
        "TRUNCATE \"監査ログデータ\"",
        "UPDATE \"仕訳訂正データ\" SET \"訂正理由\" = 'x'",
        "DELETE FROM \"仕訳訂正データ\""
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

    @Test
    void 印に応じて更新と削除の権限が分かれる() throws SQLException {
        アプリで実行する("UPDATE \"利用者マスタ\" SET \"連続失敗回数\" = 0");
        アプリで実行する("UPDATE \"仕訳\" SET \"摘要\" = '見本'");
        アプリで実行する("DELETE FROM \"仕訳\"");
        権限がない("DELETE FROM \"利用者マスタ\"");
    }

    /** 表を足したら、設計の一覧（データモデル 7.5）に合わせてここに足す。 */
    @Test
    void 表の権限の印が設計の一覧と一致する() throws SQLException {
        assertThat(表ごとの印()).containsExactlyInAnyOrderEntriesOf(Map.ofEntries(
                Map.entry("変更ログ", APPEND_ONLY),
                Map.entry("監査ログデータ", APPEND_ONLY),
                Map.entry("仕訳訂正データ", APPEND_ONLY),
                Map.entry("会計期間履歴データ", APPEND_ONLY),
                Map.entry("利用者マスタ", NO_DELETE),
                Map.entry("取込データ", NO_DELETE),
                Map.entry("課税取引マスタ", NO_DELETE),
                Map.entry("勘定科目マスタ", NO_DELETE),
                Map.entry("勘定科目構成マスタ", NO_DELETE),
                Map.entry("会計年度マスタ", NO_DELETE),
                Map.entry("会計期間マスタ", NO_DELETE),
                Map.entry("製品系列マスタ", NO_DELETE),
                Map.entry("製品マスタ", NO_DELETE),
                Map.entry("取引先マスタ", NO_DELETE),
                Map.entry("月次勘定科目残高", NO_DELETE),
                Map.entry("採番マスタ", NO_DELETE),
                Map.entry("採番履歴データ", NO_DELETE),
                Map.entry("仕訳", ""),
                Map.entry("仕訳明細", ""),
                Map.entry("仕訳貸借明細", "")));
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
        try (Connection connection = AccountingDatabase.connectAsApp();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
