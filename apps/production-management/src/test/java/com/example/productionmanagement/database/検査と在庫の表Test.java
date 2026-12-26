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

/** 検査、在庫、引当の表の制約（データモデル 7.2、8.2、8.3）。 */
class 検査と在庫の表Test {

    private static final String 検査の列 = "\"工程検査データ\" (\"工程検査番号\", \"作業指示番号\", \"検査回\", \"工程コード\", "
            + "\"品目コード\", \"検査日\", \"検査担当者コード\", \"検査数量\", \"合格数\", \"不合格数\", \"判定\", \"確定要求ID\"";
    private static final String 在庫の列 = "\"在庫情報\" (\"場所コード\", \"品目コード\", \"作業指示番号\", \"在庫開始日\"";
    private static final String 受払の列 = "\"在庫受払データ\" (\"在庫ID\", \"受払連番\", \"受払区分\", \"在庫増減数\", "
            + "\"引当増減数\", \"受払日時\", \"受注引当ID\", \"工程検査番号\"";
    private static final String 引当の列 =
            "\"受注引当データ\" (\"受注明細ID\", \"在庫ID\", \"引当数量\", \"引当契機\", \"引当要求ID\"";
    private static final String 在庫 =
            "(SELECT \"ID\" FROM \"在庫情報\" WHERE \"品目コード\" = 'STK-T' AND \"作業指示番号\" = 'LT-STK-T')";
    private static final String 明細 = "(SELECT \"ID\" FROM \"受注明細データ\" WHERE \"受注番号\" = 'SO-STK-T')";
    private static final String 引当 = "(SELECT \"ID\" FROM \"受注引当データ\" WHERE \"在庫ID\" = " + 在庫 + ")";
    private static final String 要求 = "'22222222-2222-2222-2222-222222222222'";

    @BeforeAll
    static void 検査から引当までを用意する() throws SQLException {
        登録する("\"品目マスタ\" (\"品目コード\", \"品名\", \"品目区分\", \"製品区分\", \"材質\", \"単位コード\"",
                "'STK-T', 'A', '製品', 'プレス加工製品', 'アルミ', 'PCS'");
        登録する("\"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\"", "'CUS-STK-T', '顧客', '得意先'");
        登録する("\"納品先マスタ\" (\"取引先コード\", \"納品先番号\", \"納品先名\"", "'CUS-STK-T', 1, '倉庫'");
        登録する("\"顧客マスタ\" (\"取引先コード\", \"顧客区分\", \"発注方式\", \"納期条件区分\"",
                "'CUS-STK-T', '卸売企業', '月次依頼', '納品指定日'");
        登録する("\"受注データ\" (\"受注番号\", \"取引先コード\", \"受注日\", \"発注方式\"",
                "'SO-STK-T', 'CUS-STK-T', '2027-01-04', '月次依頼'");
        登録する("\"受注明細データ\" (\"受注番号\", \"受注行番号\", \"取引先コード\", \"品目コード\", \"受注数量\", \"納期\", "
                + "\"納品先番号\"", "'SO-STK-T', 1, 'CUS-STK-T', 'STK-T', 100, '2027-02-26', 1");
        登録する("\"作業指示データ\" (\"作業指示番号\", \"作業指示日\", \"品目コード\", \"作業指示数\", \"場所コード\"",
                "'LT-STK-T', '2027-01-04', 'STK-T', 100, 'WH-PRODUCT'");
        登録する("\"担当者マスタ\" (\"担当者コード\", \"担当者名\", \"部門コード\"", "'WK-STK-T', '担当', '200'");
        登録する(検査の列, "'IN-T1', 'LT-STK-T', 1, 'FINISH', 'STK-T', '2027-01-08', 'WK-STK-T', 100, 100, 0, '合格', " + 要求);
        登録する(在庫の列, "'WH-PRODUCT', 'STK-T', 'LT-STK-T', '2027-01-08'");
        登録する(在庫の列, "'WH-PRODUCT', 'STK-T', NULL, '2027-01-08'");
        登録する(引当の列, 明細 + ", " + 在庫 + ", 60, '検査時自動', " + 要求);
        登録する(受払の列, 在庫 + ", 1, '検査入庫', 100, 0, '2027-01-08', NULL, 'IN-T1'");
        登録する(受払の列, 在庫 + ", 2, '引当', 0, 60, '2027-01-09', " + 引当 + ", NULL");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_工程検査_工程検査番号        | 'IN-T1', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '合格'
            UK_工程検査_作業指示番号_検査回 | 'IN-T2', 'LT-STK-T', 1, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '合格'
            FK_工程検査_作業指示            | 'IN-T2', 'なし', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '合格'
            FK_工程検査_工程                | 'IN-T2', 'LT-STK-T', 2, 'なし', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '合格'
            FK_工程検査_品目                | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'なし', now(), 'WK-STK-T', 1, 1, 0, '合格'
            FK_工程検査_担当者              | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'なし', 1, 1, 0, '合格'
            CK_工程検査_検査回              | 'IN-T2', 'LT-STK-T', 0, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '合格'
            CK_工程検査_検査数量            | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 0, 0, 0, '合格'
            CK_工程検査_数量の合計          | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 3, 1, 1, '不合格'
            CK_工程検査_数量の合計          | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 2, -1, '不合格'
            CK_工程検査_判定                | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 2, 1, 1, '合格'
            CK_工程検査_判定                | 'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '不合格'
            """)
    void 規則に合わない検査は登録できない(String 制約, String 値) {
        規則に反する(検査の列, 値 + ", gen_random_uuid()", 制約);
    }

    @Test
    void 同じ要求の検査と引当は二つ登録できない() {
        規則に反する(検査の列, "'IN-T2', 'LT-STK-T', 2, 'FINISH', 'STK-T', now(), 'WK-STK-T', 1, 1, 0, '合格', " + 要求,
                "UK_工程検査_確定要求ID");
        規則に反する(引当の列, 明細 + ", " + 在庫 + ", 1, '手動', " + 要求, "UK_受注引当_引当要求ID");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_在庫_場所_品目_作業指示 | 'WH-PRODUCT', 'STK-T', 'LT-STK-T'
            UK_在庫_場所_品目_作業指示 | 'WH-PRODUCT', 'STK-T', NULL
            FK_在庫_場所               | 'なし', 'STK-T', 'LT-STK-T'
            FK_在庫_品目               | 'WH-PRODUCT', 'なし', 'LT-STK-T'
            FK_在庫_作業指示           | 'WH-PRODUCT', 'STK-T', 'なし'
            """)
    void 同じ在庫の単位は一つだけになる(String 制約, String 値) {
        規則に反する(在庫の列, 値 + ", now()", 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_在庫受払_在庫ID_受払連番 | :在庫, 1, '引当', 0, 1, now(), :引当, NULL
            UK_在庫受払_工程検査番号    | :在庫, 3, '検査入庫', 1, 0, now(), NULL, 'IN-T1'
            FK_在庫受払_在庫            | 0, 3, '引当', 0, 1, now(), :引当, NULL
            FK_在庫受払_受注引当        | :在庫, 3, '引当', 0, 1, now(), 0, NULL
            FK_在庫受払_工程検査        | :在庫, 3, '検査入庫', 1, 0, now(), NULL, 'なし'
            CK_在庫受払_受払連番        | :在庫, 0, '引当', 0, 1, now(), :引当, NULL
            CK_在庫受払_増減            | :在庫, 3, '検査入庫', 0, 0, now(), NULL, 'なし'
            CK_在庫受払_増減            | :在庫, 3, '検査入庫', 1, 1, now(), NULL, 'なし'
            CK_在庫受払_増減            | :在庫, 3, '引当', 1, 1, now(), :引当, NULL
            CK_在庫受払_増減            | :在庫, 3, '引当', 0, -1, now(), :引当, NULL
            CK_在庫受払_増減            | :在庫, 3, '引当解除', 0, 1, now(), :引当, NULL
            CK_在庫受払_増減            | :在庫, 3, '出荷', -1, 0, now(), :引当, NULL
            CK_在庫受払_増減            | :在庫, 3, '棚卸調整', 0, 0, now(), NULL, NULL
            CK_在庫受払_参照            | :在庫, 3, '検査入庫', 1, 0, now(), NULL, NULL
            CK_在庫受払_参照            | :在庫, 3, '引当', 0, 1, now(), NULL, NULL
            CK_在庫受払_参照            | :在庫, 3, '出荷', -1, -1, now(), NULL, NULL
            """)
    void 区分と増減が合わない受払は登録できない(String 制約, String 値) {
        規則に反する(受払の列, 値.replace(":在庫", 在庫).replace(":引当", 引当), 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            FK_受注引当_受注明細 | 0, :在庫, 1
            FK_受注引当_在庫     | :明細, 0, 1
            CK_受注引当_引当数量 | :明細, :在庫, 0
            """)
    void 規則に合わない引当は登録できない(String 制約, String 値) {
        規則に反する(引当の列, 値.replace(":在庫", 在庫).replace(":明細", 明細) + ", '手動', gen_random_uuid()", 制約);
    }

    @Test
    void 在庫の残高は_受払の合計になる() throws SQLException {
        assertThat(読む("""
                SELECT concat_ws(' ', "在庫数量"::int, "引当済数"::int, "未引当数"::int, "最終入出庫日") FROM "在庫残高"
                WHERE "品目コード" = 'STK-T' ORDER BY "作業指示番号\"""")).containsExactly("100 60 40 2027-01-08", "0 0 0");
    }

    @Test
    void 検査番号は_年月ごとに採番する() throws SQLException {
        assertThat(読む("""
                SELECT concat_ws(' ', "プレフィックス", "採番形式", "桁数") FROM "採番マスタ"
                WHERE "採番コード" = 'INSPECTION'""")).containsExactly("IN MONTHLY 4");
    }

    private static List<String> 読む(String 文) throws SQLException {
        List<String> 値 = new ArrayList<>();
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement();
                ResultSet 行 = statement.executeQuery(文)) {
            while (行.next()) {
                値.add(行.getString(1));
            }
        }
        return 値;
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
