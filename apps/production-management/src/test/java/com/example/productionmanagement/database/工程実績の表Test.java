package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 工程実績の表の制約（データモデル 7.1）。 */
class 工程実績の表Test {

    private static final String 実績の列 = "\"工程実績データ\" (\"実績番号\", \"作業指示番号\", \"工順\", \"実績連番\", "
            + "\"実績区分\", \"加工数\", \"段取時間\", \"発生日時\", \"入力日時\", \"担当者コード\", \"確定要求ID\"";

    @BeforeAll
    static void ロットと実績を用意する() throws SQLException {
        登録する("\"品目マスタ\" (\"品目コード\", \"品名\", \"品目区分\", \"製品区分\", \"材質\", \"単位コード\"",
                "'RSLT-T', 'A', '製品', 'プレス加工製品', 'アルミ', 'PCS'");
        登録する("\"作業指示データ\" (\"作業指示番号\", \"作業指示日\", \"品目コード\", \"作業指示数\", \"場所コード\"",
                "'LT-RSLT-T', '2027-01-04', 'RSLT-T', 100, 'WH-PRODUCT'");
        登録する("\"作業指示明細データ\" (\"作業指示番号\", \"工順\", \"工程コード\"", "'LT-RSLT-T', 1, 'PRESS'");
        登録する("\"担当者マスタ\" (\"担当者コード\", \"担当者名\", \"部門コード\"", "'WK-RSLT-T', '担当', '200'");
        登録する(実績の列, "'PR-T1', 'LT-RSLT-T', 1, 1, '完了', 100, 30, now(), now(), 'WK-RSLT-T', "
                + "'11111111-1111-1111-1111-111111111111'");
        登録する(実績の列, "'PR-T2', 'LT-RSLT-T', 1, 2, '着手', NULL, NULL, now(), now(), 'WK-RSLT-T', gen_random_uuid()");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_工程実績_実績番号                   | 'PR-T1', 'LT-RSLT-T', 1, 3, '完了', 1, 1, now(), now(), 'WK-RSLT-T'
            UK_工程実績_作業指示番号_工順_実績連番 | 'PR-T3', 'LT-RSLT-T', 1, 1, '完了', 1, 1, now(), now(), 'WK-RSLT-T'
            FK_工程実績_作業指示明細               | 'PR-T3', 'LT-RSLT-T', 9, 1, '完了', 1, 1, now(), now(), 'WK-RSLT-T'
            FK_工程実績_担当者                     | 'PR-T3', 'LT-RSLT-T', 1, 3, '完了', 1, 1, now(), now(), 'なし'
            CK_工程実績_実績連番                   | 'PR-T3', 'LT-RSLT-T', 1, 0, '完了', 1, 1, now(), now(), 'WK-RSLT-T'
            CK_工程実績_加工数                     | 'PR-T3', 'LT-RSLT-T', 1, 3, '完了', NULL, 1, now(), now(), 'WK-RSLT-T'
            CK_工程実績_加工数                     | 'PR-T3', 'LT-RSLT-T', 1, 3, '着手', 1, NULL, now(), now(), 'WK-RSLT-T'
            CK_工程実績_加工数                     | 'PR-T3', 'LT-RSLT-T', 1, 3, '完了', -1, 1, now(), now(), 'WK-RSLT-T'
            CK_工程実績_段取時間                   | 'PR-T3', 'LT-RSLT-T', 1, 3, '完了', 1, -1, now(), now(), 'WK-RSLT-T'
            CK_工程実績_段取時間                   | 'PR-T3', 'LT-RSLT-T', 1, 3, '着手', NULL, 1, now(), now(), 'WK-RSLT-T'
            CK_工程実績_発生日時                   | 'PR-T3', 'LT-RSLT-T', 1, 3, '完了', 1, 1, 'infinity', now(), 'WK-RSLT-T'
            担当者コード                           | 'PR-T3', 'LT-RSLT-T', 1, 3, '完了', 1, 1, now(), now(), NULL
            """)
    void 規則に合わない実績は登録できない(String 制約, String 値) {
        規則に反する(値 + ", gen_random_uuid()", 制約);
    }

    @Test
    void 同じ確定要求の実績は二つ登録できない() {
        規則に反する("'PR-T3', 'LT-RSLT-T', 1, 3, '完了', 1, 1, now(), now(), 'WK-RSLT-T', "
                + "'11111111-1111-1111-1111-111111111111'", "UK_工程実績_確定要求ID");
    }

    @Test
    void 実績番号は_年月ごとに採番する() throws SQLException {
        List<String> 見つけた定義 = new ArrayList<>();
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement();
                ResultSet 定義 = statement.executeQuery("""
                        SELECT concat_ws(' ', "プレフィックス", "採番形式", "桁数") FROM "採番マスタ"
                        WHERE "採番コード" = 'PROCESS_RESULT'""")) {
            while (定義.next()) {
                見つけた定義.add(定義.getString(1));
            }
        }
        assertThat(見つけた定義).containsExactly("PR MONTHLY 5");
    }

    private static void 規則に反する(String 値, String 制約) {
        assertThatThrownBy(() -> 登録する(実績の列, 値)).isInstanceOf(SQLException.class)
                .hasMessageContaining("\"" + 制約 + "\"");
    }

    private static void 登録する(String 列, String 値) throws SQLException {
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO :列, "作成者", "更新者") VALUES (:値, 'test', 'test')"""
                    .replace(":列", 列).replace(":値", 値));
        }
    }
}
