package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 利用者の表の制約と初期データ（データモデル 4.3、9.6）。 */
class 利用者の表Test {

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            CK_利用者_ログインID   | 'Sato', '有効', NULL
            CK_利用者_ログインID   | 'さとう', '有効', NULL
            CK_利用者_停止日時     | 'stopped', '停止', NULL
            CK_利用者_停止日時     | 'active', '有効', now()
            UK_利用者_ログインID   | 'admin', '有効', NULL
            """, quoteCharacter = '"')
    void 規則に合わない利用者は登録できない(String 制約, String 値) {
        assertThatThrownBy(() -> アプリで読む("""
                INSERT INTO "利用者マスタ"
                    ("ログインID", "利用者状態", "停止日時", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者")
                VALUES (:値, 'テスト', '100', '!', 'test', 'test') RETURNING "ログインID\"""".replace(":値", 値)))
                .isInstanceOf(SQLException.class)
                .hasMessageContaining(制約);
    }

    @Test
    void 部門は十件で_いまも有効である() throws SQLException {
        assertThat(アプリで読む("""
                SELECT "部門コード" || ' ' || "部門名" FROM "部門マスタ" WHERE "有効終了日" IS NULL ORDER BY "部門コード\""""))
                .containsExactly("100 生産管理課", "110 資材課", "200 プレス加工課", "210 製品仕上課", "220 板金加工課",
                        "300 設計課", "310 金型製作課", "400 品質管理課", "500 営業", "900 社長");
    }

    @Test
    void 最初の利用者は管理者の役割だけを持つ() throws SQLException {
        assertThat(アプリで読む("""
                SELECT r."役割" FROM "利用者役割" r JOIN "利用者マスタ" u USING ("利用者ID") WHERE u."ログインID" = 'admin'"""))
                .containsExactly("管理者");
    }

    private List<String> アプリで読む(String sql) throws SQLException {
        List<String> 値 = new ArrayList<>();
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                値.add(rows.getString(1));
            }
        }
        return 値;
    }
}
