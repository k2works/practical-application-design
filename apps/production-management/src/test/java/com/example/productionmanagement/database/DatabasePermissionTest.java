package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** アプリケーション用の利用者の権限（データモデル 9.5、インフラ 8.2）。 */
class DatabasePermissionTest {

    /** 表を足したら、設計の一覧（データモデル 9.5）に合わせてここに足す。 */
    private static final Map<String, String> 設計の印 = Map.ofEntries(
            Map.entry("単位マスタ", "[no-delete]"),
            Map.entry("品目マスタ", "[no-delete]"),
            Map.entry("変更履歴データ", "[append-only]"),
            Map.entry("採番マスタ", "[no-delete]"),
            Map.entry("採番履歴データ", "[no-delete]"),
            Map.entry("部門マスタ", ""),
            Map.entry("担当者マスタ", "[no-delete]"),
            Map.entry("利用者マスタ", "[no-delete]"),
            Map.entry("利用者役割", ""),
            Map.entry("監査ログデータ", "[append-only]"),
            Map.entry("取引先マスタ", "[no-delete]"),
            Map.entry("納品先マスタ", ""),
            Map.entry("顧客マスタ", ""),
            Map.entry("顧客別製品コード", ""),
            Map.entry("受注データ", "[no-delete]"),
            Map.entry("発注ファイル取込履歴データ", "[append-only]"),
            Map.entry("受注明細データ", "[no-delete]"),
            Map.entry("場所マスタ", "[no-delete]"),
            Map.entry("工程マスタ", "[no-delete]"),
            Map.entry("設備マスタ", "[no-delete]"),
            Map.entry("金型マスタ", "[no-delete]"),
            Map.entry("工程表", ""),
            Map.entry("工程表設備", ""),
            Map.entry("資材マスタ", "[no-delete]"),
            Map.entry("部品構成表", ""),
            Map.entry("資材発注データ", "[no-delete]"),
            Map.entry("資材調整データ", "[append-only]"),
            Map.entry("不良データ", "[append-only]"),
            Map.entry("技能マスタ", "[append-only]"),
            Map.entry("技能マップデータ", "[no-delete]"),
            Map.entry("作業標準データ", "[append-only]"),
            Map.entry("OJT計画データ", "[no-delete]"),
            Map.entry("OJT実績データ", "[no-delete]"),
            Map.entry("販売予測データ", "[append-only]"),
            Map.entry("販売予測明細データ", "[append-only]"),
            Map.entry("需要計画データ", "[no-delete]"),
            Map.entry("金型製作案件データ", "[no-delete]"),
            Map.entry("案件工程データ", "[no-delete]"),
            Map.entry("案件記録データ", "[append-only]"),
            Map.entry("作業指示データ", "[no-delete]"),
            Map.entry("作業指示明細データ", "[no-delete]"),
            Map.entry("生産計画データ", "[append-only]"),
            Map.entry("計画版明細データ", "[append-only]"),
            Map.entry("工程実績データ", "[append-only]"),
            Map.entry("工程検査データ", "[append-only]"),
            Map.entry("検査処置データ", "[append-only]"),
            Map.entry("棚卸データ", "[no-delete]"),
            Map.entry("棚卸明細データ", "[no-delete]"),
            Map.entry("在庫調整データ", "[append-only]"),
            Map.entry("在庫情報", "[no-delete]"),
            Map.entry("在庫受払データ", "[append-only]"),
            Map.entry("受注引当データ", "[append-only]"),
            Map.entry("出荷データ", "[no-delete]"),
            Map.entry("出荷明細データ", "[no-delete]"),
            Map.entry("作業指示受注対応データ", ""));

    private static final String INSUFFICIENT_PRIVILEGE = "42501";

    private static final String INSERT_HISTORY = """
            INSERT INTO "変更履歴データ"
                ("テーブル名", "レコードID", "操作種別", "変更日時", "変更者", "作成者", "更新者")
            VALUES ('品目マスタ', 'PROD-0001', 'UPDATE', now(), 'test', 'test', 'test')""";

    @Test
    void 変更履歴は追記できる() throws SQLException {
        assertThat(アプリで実行する(INSERT_HISTORY)).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "UPDATE \"変更履歴データ\" SET \"変更者\" = 'x'",
        "DELETE FROM \"変更履歴データ\"",
        "TRUNCATE \"変更履歴データ\"",
        "UPDATE \"監査ログデータ\" SET \"結果\" = '成功'",
        "DELETE FROM \"監査ログデータ\"",
        "TRUNCATE \"監査ログデータ\"",
        "UPDATE \"生産計画データ\" SET \"版番号\" = 2",
        "DELETE FROM \"生産計画データ\"",
        "UPDATE \"計画版明細データ\" SET \"段取順\" = 2",
        "DELETE FROM \"計画版明細データ\"",
        "UPDATE \"工程実績データ\" SET \"加工数\" = 2",
        "DELETE FROM \"工程実績データ\""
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

        assertThat(アプリで実行する("UPDATE \"採番履歴データ\" SET \"最終番号\" = 2 WHERE \"採番コード\" = 'TEST'"))
                .isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "DELETE FROM \"採番履歴データ\"",
        "DELETE FROM \"採番マスタ\"",
        "DELETE FROM \"担当者マスタ\"",
        "DELETE FROM \"利用者マスタ\"",
        "DELETE FROM \"単位マスタ\"",
        "DELETE FROM \"品目マスタ\"",
        "DELETE FROM \"取引先マスタ\"",
        "DELETE FROM \"受注データ\"",
        "DELETE FROM \"受注明細データ\"",
        "DELETE FROM \"場所マスタ\"",
        "DELETE FROM \"工程マスタ\"",
        "DELETE FROM \"設備マスタ\"",
        "DELETE FROM \"金型マスタ\"",
        "DELETE FROM \"作業指示データ\"",
        "DELETE FROM \"作業指示明細データ\"",
        "ALTER TABLE \"受注明細データ\" DISABLE TRIGGER ALL",
        "CREATE TABLE \"勝手な表\" (\"ID\" integer)",
        "ALTER TABLE \"採番マスタ\" ADD COLUMN \"勝手な列\" integer",
        "DELETE FROM flyway_schema_history"
    })
    void 削除しない表の削除とスキーマの変更はできない(String sql) {
        権限がない(sql);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "UPDATE \"工程検査データ\" SET \"合格数\" = 0",
        "DELETE FROM \"工程検査データ\"",
        "DELETE FROM \"検査処置データ\"",
        "UPDATE \"在庫受払データ\" SET \"在庫増減数\" = 0",
        "DELETE FROM \"在庫受払データ\"",
        "UPDATE \"受注引当データ\" SET \"引当数量\" = 1",
        "DELETE FROM \"受注引当データ\"",
        "DELETE FROM \"在庫情報\""
    })
    void 検査と在庫の記録は書き換えも削除もできない(String sql) {
        権限がない(sql);
    }

    @Test
    void 採番マスタは更新できる() throws SQLException {
        assertThat(アプリで実行する("UPDATE \"採番マスタ\" SET \"桁数\" = 5 WHERE \"採番コード\" = 'なし'")).isZero();
    }

    /** サーバーの時刻は UTC なので、接続の時間帯によらず日本時間で入ることを確かめる。 */
    @Test
    void 作成日時の既定値は日本時間になる() throws SQLException {
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement()) {
            statement.execute("SET TIME ZONE 'UTC'");
            try (ResultSet row = statement.executeQuery(INSERT_HISTORY
                    + " RETURNING \"作成日時\" = (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo')")) {
                boolean 日本時間で入った = row.next() && row.getBoolean(1);
                assertThat(日本時間で入った).isTrue();
            }
        }
    }

    @Test
    void 移行を繰り返しても権限は変わらない() {
        ProductionDatabase.migrate();

        権限がない("DELETE FROM \"変更履歴データ\"");
    }

    @Test
    void 表の権限の印が設計の一覧と一致する() throws SQLException {
        assertThat(表ごとの印()).containsExactlyInAnyOrderEntriesOf(設計の印);
    }

    private Map<String, String> 表ごとの印() throws SQLException {
        Map<String, String> marks = new LinkedHashMap<>();
        try (Connection connection = ProductionDatabase.connectAsOwner();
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
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        }
    }

    private void 所有者で実行する(String sql) throws SQLException {
        try (Connection connection = ProductionDatabase.connectAsOwner();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
