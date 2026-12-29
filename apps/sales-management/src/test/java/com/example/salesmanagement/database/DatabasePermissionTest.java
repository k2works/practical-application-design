package com.example.salesmanagement.database;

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

/** アプリケーション用の利用者の権限（データモデル 7.5、インフラ 8.2）。 */
@Tag("postgres")
class DatabasePermissionTest {

    private static final String INSUFFICIENT_PRIVILEGE = "42501";

    private static final String INSERT_HISTORY = """
            INSERT INTO "変更履歴データ"
                ("テーブル名", "レコードID", "操作種別", "変更日時", "変更者", "作成者", "更新者")
            VALUES ('商品マスタ', 'PD000001', 'UPDATE', now(), 'test', 'test', 'test')""";

    @Test
    void 変更履歴は追記できる() throws SQLException {
        assertThat(アプリで実行する(INSERT_HISTORY)).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "UPDATE \"変更履歴データ\" SET \"変更者\" = 'x'",
        "DELETE FROM \"変更履歴データ\"",
        "DELETE FROM \"監査ログデータ\"",
        "UPDATE \"監査ログデータ\" SET \"備考\" = 'x'",
        "TRUNCATE \"変更履歴データ\"",
        "UPDATE \"店頭販売データ\" SET \"販売合計\" = 0",
        "DELETE FROM \"店頭販売明細\"",
        "UPDATE \"売上データ\" SET \"売上合計\" = 0",
        "DELETE FROM \"売上明細\"",
        "UPDATE \"店頭販売取消データ\" SET \"取消理由\" = '客の都合'"
    })
    void 追記のみの表は更新も削除もできない(String sql) {
        権限がない(sql);
    }

    @Test
    void 採番履歴は更新できる() throws SQLException {
        所有者で実行する("""
                INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者")
                VALUES ('TEST', 'テスト', 'TS', 'DAILY', 4, 'test', 'test') ON CONFLICT DO NOTHING""");
        アプリで実行する("""
                INSERT INTO "採番履歴データ" ("採番コード", "採番年月", "最終番号", "作成者", "更新者")
                VALUES ('TEST', '20270101', 1, 'test', 'test') ON CONFLICT DO NOTHING""");

        assertThat(アプリで実行する("UPDATE \"採番履歴データ\" SET \"最終番号\" = 2")).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "DELETE FROM \"採番履歴データ\"",
        "DELETE FROM \"利用者マスタ\"",
        "DELETE FROM \"商品マスタ\"",
        "CREATE TABLE \"勝手な表\" (\"ID\" integer)",
        "ALTER TABLE \"採番マスタ\" ADD COLUMN \"勝手な列\" integer",
        "DELETE FROM flyway_schema_history"
    })
    void 削除しない表の削除とスキーマの変更はできない(String sql) {
        権限がない(sql);
    }

    @Test
    void 移行を繰り返しても権限は変わらない() {
        SalesDatabase.migrate();

        権限がない("DELETE FROM \"変更履歴データ\"");
    }

    /** 表を足したら、設計の一覧（データモデル 7.5）に合わせてここに足す。 */
    @Test
    void 表の権限の印が設計の一覧と一致する() throws SQLException {
        Map<String, String> 案内の表 = Map.of("案内下書き", "[no-delete]", "案内下書き除外", "");
        Map<String, String> 期待 = new LinkedHashMap<>(案内の表);
        期待.putAll(その他の表の印());
        期待.putAll(構成と在庫の表の印());
        期待.putAll(ECの表の印());
        assertThat(表ごとの印()).containsExactlyInAnyOrderEntriesOf(期待);
    }

    private static Map<String, String> その他の表の印() {
        return Map.ofEntries(
                Map.entry("変更履歴データ", "[append-only]"),
                Map.entry("監査ログデータ", "[append-only]"),
                Map.entry("監査対象設定", ""),
                Map.entry("採番マスタ", ""),
                Map.entry("採番履歴データ", "[no-delete]"),
                Map.entry("利用者マスタ", "[no-delete]"),
                Map.entry("部門マスタ", ""),
                Map.entry("社員マスタ", ""),
                Map.entry("利用者役割", ""),
                Map.entry("役割操作権限", ""),
                Map.entry("取引先グループマスタ", ""),
                Map.entry("取引先マスタ", ""),
                Map.entry("顧客マスタ", ""),
                Map.entry("出荷先マスタ", "[no-delete]"),
                Map.entry("商品分類マスタ", ""),
                Map.entry("消費税率マスタ", ""),
                Map.entry("商品マスタ", "[no-delete]"),
                Map.entry("販路別販売単価", ""),
                Map.entry("店頭販売データ", "[append-only]"),
                Map.entry("店頭販売取消データ", "[append-only]"),
                Map.entry("提案履歴データ", "[append-only]"),
                Map.entry("提案商品明細", "[append-only]"),
                Map.entry("提案反応データ", "[append-only]"),
                Map.entry("店頭販売明細", "[append-only]"),
                Map.entry("売上データ", "[append-only]"),
                Map.entry("売上明細", "[append-only]"));
    }

    /** ギフトセットの構成と、在庫（IT23）の表の印。 */
    private static Map<String, String> 構成と在庫の表の印() {
        return Map.ofEntries(
                Map.entry("ギフトセット構成データ", "[append-only]"),
                Map.entry("ギフトセット構成明細", "[append-only]"),
                Map.entry("倉庫マスタ", "[no-delete]"),
                Map.entry("ロケーションマスタ", "[no-delete]"),
                Map.entry("入荷データ", "[append-only]"),
                Map.entry("在庫ロット", "[append-only]"),
                Map.entry("入出庫履歴データ", "[append-only]"),
                Map.entry("引当データ", "[append-only]"),
                Map.entry("引当明細データ", "[append-only]"),
                Map.entry("完成入庫データ", "[append-only]"),
                Map.entry("棚卸データ", "[append-only]"),
                Map.entry("棚卸明細データ", "[append-only]"),
                Map.entry("棚卸確定データ", "[append-only]"),
                Map.entry("商品企画データ", "[append-only]"),
                Map.entry("企画試作データ", "[append-only]"),
                Map.entry("企画状態履歴データ", "[append-only]"),
                Map.entry("企画判断データ", "[append-only]"),
                Map.entry("企画ロット紐づけデータ", "[append-only]"),
                Map.entry("企画写真データ", "[append-only]"),
                Map.entry("企画商品データ", "[append-only]"),
                Map.entry("期限閾値マスタ", ""),
                Map.entry("期限通知データ", "[append-only]"),
                Map.entry("期限通知の既読データ", "[append-only]"));
    }

    /** EC 注文（IT27）の表の印。 */
    private static Map<String, String> ECの表の印() {
        return Map.ofEntries(
                Map.entry("EC注文データ", "[append-only]"),
                Map.entry("EC注文明細データ", "[append-only]"),
                Map.entry("EC顧客データ", "[append-only]"),
                Map.entry("EC注文状態履歴データ", "[append-only]"),
                Map.entry("EC商品対応データ", "[append-only]"),
                Map.entry("EC顧客名寄せデータ", "[append-only]"),
                Map.entry("EC注文引当データ", "[append-only]"),
                Map.entry("EC出荷データ", "[append-only]"),
                Map.entry("EC出荷後キャンセルデータ", "[append-only]"),
                Map.entry("EC出荷後キャンセル対応データ", "[append-only]"),
                Map.entry("EC配送依頼出力データ", "[append-only]"),
                Map.entry("EC配送番号訂正データ", "[append-only]"));
    }

    private Map<String, String> 表ごとの印() throws SQLException {
        Map<String, String> marks = new LinkedHashMap<>();
        try (Connection connection = SalesDatabase.connectAsOwner();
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

    private int アプリで実行する(String sql) throws SQLException {
        try (Connection connection = SalesDatabase.connectAsApp();
                Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        }
    }

    private void 所有者で実行する(String sql) throws SQLException {
        try (Connection connection = SalesDatabase.connectAsOwner();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
