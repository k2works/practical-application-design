package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 品目の表の制約と初期データ（データモデル 4.1）。 */
class 品目の表Test {

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            CK_品目_品名       | 'TABLE-1', ' ', '製品', 'プレス加工製品', 'アルミ', 'PCS'
            CK_品目_製品区分   | 'TABLE-1', 'A', '製品', NULL, 'アルミ', 'PCS'
            CK_品目_製品区分   | 'TABLE-1', 'A', '材料', '板金加工製品', 'アルミ', 'PCS'
            CK_品目_製品の材質 | 'TABLE-1', 'A', '製品', '板金加工製品', NULL, 'PCS'
            FK_品目_単位       | 'TABLE-1', 'A', '製品', '板金加工製品', 'アルミ', 'なし'
            """, quoteCharacter = '"')
    void 規則に合わない品目は登録できない(String 制約, String 値) {
        規則に反する(値, 制約);
    }

    @Test
    void 同じ品目コードは二度登録できない() throws SQLException {
        登録する("'TABLE-2', 'A', '製品', '板金加工製品', 'アルミ', 'PCS'");

        規則に反する("'TABLE-2', 'B', '製品', '板金加工製品', 'アルミ', 'PCS'", "UK_品目_品目コード");
    }

    @Tag("US-38-AC3")
    @Test
    void 製品の単位と製品コードの採番の定義がある() throws SQLException {
        assertThat(アプリで読む("SELECT \"単位コード\" || ' ' || \"単位記号\" FROM \"単位マスタ\""))
                .containsExactlyInAnyOrder("PCS 個", "KG kg", "M m", "SHT 枚");
        assertThat(アプリで読む("""
                SELECT "プレフィックス" || ' ' || "採番形式" || ' ' || "桁数" FROM "採番マスタ" WHERE "採番コード" = 'ITEM'"""))
                .containsExactly("PROD SEQUENTIAL 4");
    }

    private void 規則に反する(String 値, String 制約) {
        assertThatThrownBy(() -> 登録する(値)).isInstanceOf(SQLException.class).hasMessageContaining(制約);
    }

    private void 登録する(String 値) throws SQLException {
        アプリで読む("""
                INSERT INTO "品目マスタ"
                    ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (:値, 'test', 'test') RETURNING "品目コード\"""".replace(":値", 値));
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
