package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 工程、標準工程、生産ロットの表の制約（データモデル 4.1、6.2）。 */
class 生産ロットの表Test {

    private static final String 設備の列 = "\"設備マスタ\" (\"設備コード\", \"設備名\", \"工程コード\", \"段取あり\"";
    private static final String 標準工程の列 =
            "\"工程表\" (\"品目コード\", \"工順\", \"工程コード\", \"段取時間\", \"基準加工数\", \"金型コード\"";
    private static final String ロットの列 = "\"作業指示データ\" (\"作業指示番号\", \"作業指示日\", \"品目コード\", "
            + "\"作業指示数\", \"場所コード\", \"持越元作業指示番号\"";
    private static final String 工程の列 = "\"作業指示明細データ\" (\"作業指示番号\", \"工順\", \"工程コード\", "
            + "\"設備コード\", \"予定日\", \"段取順\"";
    private static final String 対応の列 = "\"作業指示受注対応データ\" (\"作業指示番号\", \"受注明細ID\", \"対応数量\"";

    @BeforeAll
    static void 受注と標準工程とロットを用意する() throws SQLException {
        登録する("\"品目マスタ\" (\"品目コード\", \"品名\", \"品目区分\", \"製品区分\", \"材質\", \"単位コード\"",
                "'LOT-T', 'A', '製品', 'プレス加工製品', 'アルミ', 'PCS'");
        登録する("\"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\"", "'LOT-T', 'A', '得意先'");
        登録する("\"納品先マスタ\" (\"取引先コード\", \"納品先番号\", \"納品先名\"", "'LOT-T', 1, '倉庫'");
        登録する("\"受注データ\" (\"受注番号\", \"取引先コード\", \"受注日\", \"発注方式\"",
                "'SO-LOT-T', 'LOT-T', '2027-01-04', '月次依頼'");
        登録する("\"受注明細データ\" (\"ID\", \"受注番号\", \"受注行番号\", \"取引先コード\", \"品目コード\", \"受注数量\", "
                + "\"納期\", \"納品先番号\"", "-1, 'SO-LOT-T', 1, 'LOT-T', 'LOT-T', 100, '2027-02-26', 1");
        登録する(設備の列, "'PRS-T', 'プレス機', 'PRESS', true");
        登録する(標準工程の列, "'LOT-T', 1, 'PRESS', NULL, NULL, NULL");
        登録する(ロットの列, "'LT-T-1', '2027-01-05', 'LOT-T', 100, 'WH-PRODUCT', NULL");
        登録する(工程の列, "'LT-T-1', 1, 'PRESS', 'PRS-T', '2027-01-06', 1");
        登録する(対応の列, "'LT-T-1', -1, 100");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            CK_設備_設備名 | 'PRS-T2', ' ', 'PRESS', true
            FK_設備_工程   | 'PRS-T2', 'A', 'なし', true
            """)
    void 規則に合わない設備は登録できない(String 制約, String 値) {
        規則に反する(設備の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_工程表_品目コード_工順       | 'LOT-T', 1, 'ASM', NULL, NULL, NULL
            UK_工程表_品目コード_工程コード | 'LOT-T', 2, 'PRESS', NULL, NULL, NULL
            FK_工程表_品目                  | 'なし', 1, 'PRESS', NULL, NULL, NULL
            FK_工程表_工程                  | 'LOT-T', 2, 'なし', NULL, NULL, NULL
            FK_工程表_金型                  | 'LOT-T', 2, 'ASM', NULL, NULL, 'なし'
            CK_工程表_工順                  | 'LOT-T', 0, 'ASM', NULL, NULL, NULL
            CK_工程表_段取時間              | 'LOT-T', 2, 'ASM', -1, NULL, NULL
            CK_工程表_基準加工数            | 'LOT-T', 2, 'ASM', NULL, 0, NULL
            """)
    void 規則に合わない標準工程は登録できない(String 制約, String 値) {
        規則に反する(標準工程の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_作業指示_作業指示番号 | 'LT-T-1', '2027-01-05', 'LOT-T', 1, 'WH-PRODUCT', NULL
            CK_作業指示_作業指示数   | 'LT-T-2', '2027-01-05', 'LOT-T', 0, 'WH-PRODUCT', NULL
            CK_作業指示_持越元       | 'LT-T-2', '2027-01-05', 'LOT-T', 1, 'WH-PRODUCT', 'LT-T-2'
            FK_作業指示_持越元       | 'LT-T-2', '2027-01-05', 'LOT-T', 1, 'WH-PRODUCT', 'なし'
            FK_作業指示_品目         | 'LT-T-2', '2027-01-05', 'なし', 1, 'WH-PRODUCT', NULL
            FK_作業指示_場所         | 'LT-T-2', '2027-01-05', 'LOT-T', 1, 'なし', NULL
            """)
    void 規則に合わないロットは登録できない(String 制約, String 値) {
        規則に反する(ロットの列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_作業指示明細_作業指示番号_工順        | 'LT-T-1', 1, 'ASM', NULL, NULL, NULL
            UK_作業指示明細_設備コード_予定日_段取順 | 'LT-T-1', 2, 'ASM', 'PRS-T', '2027-01-06', 1
            FK_作業指示明細_作業指示                 | 'なし', 1, 'PRESS', NULL, NULL, NULL
            FK_作業指示明細_工程                     | 'LT-T-1', 2, 'なし', NULL, NULL, NULL
            FK_作業指示明細_設備                     | 'LT-T-1', 2, 'ASM', 'なし', NULL, NULL
            CK_作業指示明細_工順                     | 'LT-T-1', 0, 'ASM', NULL, NULL, NULL
            CK_作業指示明細_段取順                   | 'LT-T-1', 2, 'ASM', NULL, NULL, 0
            """)
    void 規則に合わないロットの工程は登録できない(String 制約, String 値) {
        規則に反する(工程の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_作業指示受注対応_作業指示番号_受注明細ID | 'LT-T-1', -1, 1
            CK_作業指示受注対応_対応数量                | 'LT-T-1', -1, 0
            FK_作業指示受注対応_作業指示                | 'なし', -1, 1
            FK_作業指示受注対応_受注明細                | 'LT-T-1', -2, 1
            """)
    void 規則に合わない受注との対応は登録できない(String 制約, String 値) {
        規則に反する(対応の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource({"工程表, 品目コード", "作業指示受注対応データ, 作業指示番号"})
    void 標準工程と受注との対応は削除できる(String 表, String 列) {
        assertThatCode(() -> アプリで実行する("DELETE FROM \"" + 表 + "\" WHERE \"" + 列 + "\" = 'なし'"))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', quoteCharacter = '`', textBlock = """
            SELECT string_agg("工程コード", ' ' ORDER BY "順序") FROM "工程マスタ" WHERE "作成者" = 'system' ; PRESS ASM FINISH SHEET
            SELECT "場所名" FROM "場所マスタ" WHERE "場所コード" = 'WH-PRODUCT' ; 製品倉庫
            SELECT "プレフィックス" || "採番形式" || "桁数" FROM "採番マスタ" WHERE "採番コード" = 'WORK_ORDER' ; LTDAILY3
            """)
    void 初期データがある(String sql, String 期待) throws SQLException {
        assertThat(アプリで読む(sql)).isEqualTo(期待);
    }

    @Test
    void 段取順は_一度空にすれば入れ替えられる() throws SQLException {
        登録する(ロットの列, "'LT-T-3', '2027-01-05', 'LOT-T', 1, 'WH-PRODUCT', NULL");
        登録する(工程の列, "'LT-T-3', 1, 'PRESS', 'PRS-T', '2027-01-07', 1");
        登録する(工程の列, "'LT-T-3', 2, 'ASM', 'PRS-T', '2027-01-07', 2");

        for (String 更新 : List.of("NULL", "3 - \"工順\"")) {
            アプリで実行する("UPDATE \"作業指示明細データ\" SET \"段取順\" = " + 更新 + " WHERE \"作業指示番号\" = 'LT-T-3'");
        }

        assertThat(アプリで読む("""
                SELECT string_agg("段取順"::text, ' ' ORDER BY "工順")
                FROM "作業指示明細データ" WHERE "作業指示番号" = 'LT-T-3'""")).isEqualTo("2 1");
    }

    private static String アプリで読む(String sql) throws SQLException {
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement();
                ResultSet row = statement.executeQuery(sql)) {
            return row.next() ? row.getString(1) : "";
        }
    }

    private static void 規則に反する(String 列, String 値, String 制約) {
        assertThatThrownBy(() -> 登録する(列, 値)).isInstanceOf(SQLException.class)
                .hasMessageContaining("\"" + 制約 + "\"");
    }

    private static void 登録する(String 列, String 値) throws SQLException {
        アプリで実行する("""
                INSERT INTO :列, "作成者", "更新者") VALUES (:値, 'test', 'test')"""
                .replace(":列", 列).replace(":値", 値));
    }

    private static void アプリで実行する(String sql) throws SQLException {
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
