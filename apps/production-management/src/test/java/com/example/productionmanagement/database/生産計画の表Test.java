package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 確定した計画の版の表の制約（データモデル 6.3）。 */
class 生産計画の表Test {

    private static final String 版の列 = "\"生産計画データ\" (\"ID\", \"対象週開始日\", \"版番号\", \"確定日時\"";
    private static final String 行の列 = "\"計画版明細データ\" (\"計画ID\", \"作業指示明細ID\", \"作業指示番号\", "
            + "\"作業指示数\", \"予定日\", \"設備コード\", \"段取順\"";

    @BeforeAll
    static void ロットと版を用意する() throws SQLException {
        登録する("\"品目マスタ\" (\"品目コード\", \"品名\", \"品目区分\", \"製品区分\", \"材質\", \"単位コード\"",
                "'PLAN-T', 'A', '製品', 'プレス加工製品', 'アルミ', 'PCS'");
        登録する("\"設備マスタ\" (\"設備コード\", \"設備名\", \"工程コード\", \"段取あり\"",
                "'PLN-T', 'プレス機', 'PRESS', true");
        登録する("\"作業指示データ\" (\"作業指示番号\", \"作業指示日\", \"品目コード\", \"作業指示数\", \"場所コード\"",
                "'LT-PLAN-T', '2027-01-04', 'PLAN-T', 100, 'WH-PRODUCT'");
        登録する("\"作業指示明細データ\" (\"ID\", \"作業指示番号\", \"工順\", \"工程コード\"",
                "-11, 'LT-PLAN-T', 1, 'PRESS'");
        登録する("\"作業指示明細データ\" (\"ID\", \"作業指示番号\", \"工順\", \"工程コード\"",
                "-12, 'LT-PLAN-T', 2, 'ASM'");
        登録する(版の列, "-1, '2001-01-01', 1, now()");
        登録する(行の列, "-1, -11, 'LT-PLAN-T', 100, '2001-01-02', 'PLN-T', 1");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_生産計画_対象週開始日_版番号 | -2, '2001-01-01', 1, now()
            CK_生産計画_対象週開始日       | -2, '2001-01-02', 1, now()
            CK_生産計画_版番号             | -2, '2001-01-08', 0, now()
            """)
    void 規則に合わない版は登録できない(String 制約, String 値) {
        規則に反する(版の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_計画版明細_計画ID_作業指示明細ID         | -1, -11, 'LT-PLAN-T', 100, '2001-01-03', 'PLN-T', 1
            UK_計画版明細_計画ID_設備コード_予定日_段取順 | -1, -12, 'LT-PLAN-T', 100, '2001-01-02', 'PLN-T', 1
            FK_計画版明細_計画                          | -9, -12, 'LT-PLAN-T', 100, '2001-01-02', 'PLN-T', 2
            FK_計画版明細_作業指示明細                  | -1, -99, 'LT-PLAN-T', 100, '2001-01-02', 'PLN-T', 2
            FK_計画版明細_作業指示                      | -1, -12, 'なし', 100, '2001-01-02', 'PLN-T', 2
            FK_計画版明細_設備                          | -1, -12, 'LT-PLAN-T', 100, '2001-01-02', 'なし', 2
            CK_計画版明細_作業指示数                    | -1, -12, 'LT-PLAN-T', 0, '2001-01-02', 'PLN-T', 2
            CK_計画版明細_段取順                        | -1, -12, 'LT-PLAN-T', 100, '2001-01-02', 'PLN-T', 0
            予定日                                      | -1, -12, 'LT-PLAN-T', 100, NULL, 'PLN-T', 2
            設備コード                                  | -1, -12, 'LT-PLAN-T', 100, '2001-01-02', NULL, 2
            """)
    void 規則に合わない版の行は登録できない(String 制約, String 値) {
        規則に反する(行の列, 値, 制約);
    }

    private static void 規則に反する(String 列, String 値, String 制約) {
        assertThatThrownBy(() -> 登録する(列, 値)).isInstanceOf(SQLException.class)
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
