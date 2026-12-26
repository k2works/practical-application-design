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

/** 出荷の表の制約（データモデル 8.5）。 */
class 出荷の表Test {

    private static final String 出荷の列 = "\"出荷データ\" (\"出荷番号\", \"取引先コード\", \"納品先番号\", \"出荷予定日\", "
            + "\"ステータス\", \"出荷日\", \"納品日\", \"指示要求ID\", \"納品要求ID\"";
    private static final String 明細の列 = "\"出荷明細データ\" (\"出荷番号\", \"出荷行番号\", \"受注明細ID\", \"受注引当ID\", "
            + "\"品目コード\", \"指示数量\", \"実績数量\"";
    private static final String 受払の列 = "\"在庫受払データ\" (\"在庫ID\", \"受払連番\", \"受払区分\", \"在庫増減数\", "
            + "\"引当増減数\", \"受払日時\", \"受注引当ID\", \"出荷明細ID\"";
    private static final String 受注明細 = "(SELECT \"ID\" FROM \"受注明細データ\" WHERE \"受注番号\" = 'SO-SHP-T')";
    private static final String 在庫 = "(SELECT \"ID\" FROM \"在庫情報\" WHERE \"品目コード\" = 'SHP-T')";
    private static final String 引当 = "(SELECT \"ID\" FROM \"受注引当データ\" WHERE \"在庫ID\" = " + 在庫 + ")";
    private static final String 出荷明細 = "(SELECT \"ID\" FROM \"出荷明細データ\" WHERE \"出荷番号\" = 'SH-T1')";
    private static final String 要求 = "'33333333-3333-3333-3333-333333333333'";

    @BeforeAll
    static void 引当から出荷までを用意する() throws SQLException {
        登録する("\"品目マスタ\" (\"品目コード\", \"品名\", \"品目区分\", \"製品区分\", \"材質\", \"単位コード\"",
                "'SHP-T', 'A', '製品', 'プレス加工製品', 'アルミ', 'PCS'");
        登録する("\"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\"", "'CUS-SHP-T', '顧客', '得意先'");
        登録する("\"納品先マスタ\" (\"取引先コード\", \"納品先番号\", \"納品先名\"", "'CUS-SHP-T', 1, '倉庫'");
        登録する("\"顧客マスタ\" (\"取引先コード\", \"顧客区分\", \"発注方式\", \"納期条件区分\"",
                "'CUS-SHP-T', '卸売企業', '月次依頼', '納品指定日'");
        登録する("\"受注データ\" (\"受注番号\", \"取引先コード\", \"受注日\", \"発注方式\"",
                "'SO-SHP-T', 'CUS-SHP-T', '2027-01-04', '月次依頼'");
        登録する("\"受注明細データ\" (\"受注番号\", \"受注行番号\", \"取引先コード\", \"品目コード\", \"受注数量\", \"納期\", "
                + "\"納品先番号\"", "'SO-SHP-T', 1, 'CUS-SHP-T', 'SHP-T', 100, '2027-02-26', 1");
        登録する("\"在庫情報\" (\"場所コード\", \"品目コード\", \"在庫開始日\"", "'WH-PRODUCT', 'SHP-T', '2027-01-08'");
        登録する("\"受注引当データ\" (\"受注明細ID\", \"在庫ID\", \"引当数量\", \"引当契機\", \"引当要求ID\"",
                受注明細 + ", " + 在庫 + ", 100, '手動', gen_random_uuid()");
        登録する(出荷の列, "'SH-T1', 'CUS-SHP-T', 1, '2027-02-25', '出荷指示', NULL, NULL, " + 要求 + ", NULL");
        登録する(明細の列, "'SH-T1', 1, " + 受注明細 + ", " + 引当 + ", 'SHP-T', 100, NULL");
        登録する(受払の列, 在庫 + ", 1, '出荷', -1, -1, now(), " + 引当 + ", " + 出荷明細);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_出荷_出荷番号 | 'SH-T1', 'CUS-SHP-T', 1, now(), '出荷指示', NULL, NULL, :新, NULL
            UK_出荷_指示要求ID | 'SH-T2', 'CUS-SHP-T', 1, now(), '出荷指示', NULL, NULL, :要求, NULL
            FK_出荷_納品先 | 'SH-T2', 'CUS-SHP-T', 2, now(), '出荷指示', NULL, NULL, :新, NULL
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '出荷指示', now(), NULL, :新, NULL
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '出荷済', NULL, NULL, :新, NULL
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '出荷済', now(), now(), :新, :新
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '納品済', now(), NULL, :新, :新
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '納品済', '2027-02-02', '2027-02-01', :新, :新
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '納品済', now(), now(), :新, NULL
            CK_出荷_日付 | 'SH-T2', 'CUS-SHP-T', 1, now(), '取消', now(), NULL, :新, NULL
            CK_出荷_要求ID | 'SH-T2', 'CUS-SHP-T', 1, now(), '出荷指示', NULL, NULL, NULL, NULL
            """)
    void 状態と日付が合わない出荷は登録できない(String 制約, String 値) {
        規則に反する(出荷の列, 値.replace(":要求", 要求).replace(":新", "gen_random_uuid()"), 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_出荷明細_出荷番号_出荷行番号 | 'SH-T1', 1, :明細, :引当, 'SHP-T', 1, NULL
            FK_出荷明細_出荷 | 'なし', 2, :明細, :引当, 'SHP-T', 1, NULL
            FK_出荷明細_受注明細 | 'SH-T1', 2, 0, :引当, 'SHP-T', 1, NULL
            FK_出荷明細_受注引当 | 'SH-T1', 2, :明細, 0, 'SHP-T', 1, NULL
            FK_出荷明細_品目 | 'SH-T1', 2, :明細, :引当, 'なし', 1, NULL
            CK_出荷明細_出荷行番号 | 'SH-T1', 0, :明細, :引当, 'SHP-T', 1, NULL
            CK_出荷明細_指示数量 | 'SH-T1', 2, :明細, :引当, 'SHP-T', 0, NULL
            CK_出荷明細_実績数量 | 'SH-T1', 2, :明細, :引当, 'SHP-T', 1, 2
            CK_出荷明細_実績数量 | 'SH-T1', 2, :明細, :引当, 'SHP-T', 1, -1
            """)
    void 規則に合わない出荷明細は登録できない(String 制約, String 値) {
        規則に反する(明細の列, 値.replace(":明細", 受注明細).replace(":引当", 引当), 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            UK_在庫受払_出荷明細ID | :在庫, 2, '出荷', -1, -1, now(), :引当, :出荷明細
            FK_在庫受払_出荷明細 | :在庫, 2, '出荷', -1, -1, now(), :引当, 0
            CK_在庫受払_出荷明細 | :在庫, 2, '出荷', -1, -1, now(), :引当, NULL
            CK_在庫受払_出荷明細 | :在庫, 2, '引当', 0, 1, now(), :引当, :出荷明細
            CK_在庫受払_増減 | :在庫, 2, '出荷', -1, 0, now(), :引当, :出荷明細
            CK_在庫受払_参照 | :在庫, 2, '出荷', -1, -1, now(), NULL, :出荷明細
            """)
    void 払出は_一つの出荷明細から一度だけになる(String 制約, String 値) {
        規則に反する(受払の列, 値.replace(":在庫", 在庫).replace(":引当", 引当).replace(":出荷明細", 出荷明細), 制約);
    }

    @Test
    void 出荷番号は_年月ごとに採番する() throws SQLException {
        try (Connection connection = ProductionDatabase.connectAsApp();
                Statement statement = connection.createStatement();
                ResultSet 行 = statement.executeQuery("""
                        SELECT concat_ws(' ', "プレフィックス", "採番形式", "桁数") FROM "採番マスタ"
                        WHERE "採番コード" = 'SHIPMENT'""")) {
            List<String> 決まり = new ArrayList<>();
            while (行.next()) {
                決まり.add(行.getString(1));
            }
            assertThat(決まり).containsExactly("SH MONTHLY 4");
        }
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
