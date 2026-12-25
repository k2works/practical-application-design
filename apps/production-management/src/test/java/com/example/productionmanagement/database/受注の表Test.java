package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 顧客、納品先、受注の表の制約（データモデル 4.2、5.2）。 */
class 受注の表Test {

    private static final String 顧客の列 =
            "\"顧客マスタ\" (\"取引先コード\", \"顧客区分\", \"発注方式\", \"納期条件区分\", \"納期日数\", \"既定納品先番号\"";
    private static final String 受注の列 =
            "\"受注データ\" (\"受注番号\", \"取引先コード\", \"受注日\", \"発注方式\", \"発注日\"";
    private static final String 明細の列 = "\"受注明細データ\" (\"受注番号\", \"受注行番号\", \"取引先コード\", "
            + "\"品目コード\", \"受注数量\", \"納期\", \"納品先番号\", \"ステータス\", \"取消日時\"";

    @BeforeAll
    static void 顧客と製品と受注を用意する() throws SQLException {
        登録する("\"品目マスタ\" (\"品目コード\", \"品名\", \"品目区分\", \"製品区分\", \"材質\", \"単位コード\"",
                "'ORDER-T', 'A', '製品', 'プレス加工製品', 'アルミ', 'PCS'");
        for (String 取引先 : new String[] {"ORDER-T1", "ORDER-T2"}) {
            登録する("\"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\"", "'" + 取引先 + "', 'A', '得意先'");
        }
        登録する("\"納品先マスタ\" (\"取引先コード\", \"納品先番号\", \"納品先名\"", "'ORDER-T1', 1, '倉庫'");
        登録する(顧客の列, "'ORDER-T1', '卸売企業', '月次依頼', '納品指定日', NULL, 1");
        登録する(受注の列, "'SO-T-1', 'ORDER-T1', '2027-01-04', '月次依頼', NULL");
        登録する(明細の列, "'SO-T-1', 1, 'ORDER-T1', 'ORDER-T', 100, '2027-02-26', 1, '受注済', NULL");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            CK_顧客_納期日数       | 'ORDER-T2', 'X社PB', '週次発注', '発注日起算', NULL, NULL
            CK_顧客_納期日数       | 'ORDER-T2', '卸売企業', '月次依頼', '納品指定日', 7, NULL
            CK_顧客_納期日数の範囲 | 'ORDER-T2', 'X社PB', '週次発注', '発注日起算', -1, NULL
            FK_顧客_既定納品先     | 'ORDER-T2', '卸売企業', '月次依頼', '納品指定日', NULL, 1
            """)
    void 規則に合わない顧客は登録できない(String 制約, String 値) {
        規則に反する(顧客の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            CK_受注_発注日   | 'SO-T-2', 'ORDER-T1', '2027-01-04', '週次発注', NULL
            CK_受注_発注日   | 'SO-T-2', 'ORDER-T1', '2027-01-04', '月次依頼', '2027-01-04'
            UK_受注_受注番号 | 'SO-T-1', 'ORDER-T1', '2027-01-04', '月次依頼', NULL
            FK_受注_取引先   | 'SO-T-2', 'なし', '2027-01-04', '月次依頼', NULL
            """)
    void 規則に合わない受注は登録できない(String 制約, String 値) {
        規則に反する(受注の列, 値, 制約);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            CK_受注明細_受注数量            | 2, 'ORDER-T1', 'ORDER-T', 0, '2027-02-26', 1, '受注済', NULL
            CK_受注明細_取消日時            | 2, 'ORDER-T1', 'ORDER-T', 1, '2027-02-26', 1, '取消', NULL
            CK_受注明細_受注行番号          | 0, 'ORDER-T1', 'ORDER-T', 1, '2027-02-26', 1, '受注済', NULL
            UK_受注明細_受注番号_受注行番号 | 1, 'ORDER-T1', 'ORDER-T', 1, '2027-02-26', 1, '受注済', NULL
            FK_受注明細_受注                | 2, 'ORDER-T2', 'ORDER-T', 1, '2027-02-26', 1, '受注済', NULL
            FK_受注明細_品目                | 2, 'ORDER-T1', 'なし', 1, '2027-02-26', 1, '受注済', NULL
            FK_受注明細_納品先              | 2, 'ORDER-T1', 'ORDER-T', 1, '2027-02-26', 9, '受注済', NULL
            """)
    void 規則に合わない受注明細は登録できない(String 制約, String 値) {
        規則に反する(明細の列, "'SO-T-1', " + 値, 制約);
    }

    @ParameterizedTest
    @CsvSource({"納品先マスタ", "顧客マスタ"})
    void 誤って登録した顧客の条件と納品先は削除できる(String 表) {
        assertThatCode(() -> アプリで実行する("DELETE FROM \"" + 表 + "\" WHERE \"取引先コード\" = 'なし'"))
                .doesNotThrowAnyException();
    }

    @Test
    void 受注番号の採番の定義がある() throws SQLException {
        assertThat(アプリで読む("""
                SELECT "プレフィックス" || ' ' || "採番形式" || ' ' || "桁数" FROM "採番マスタ" WHERE "採番コード" = 'ORDER'"""))
                .isEqualTo("SO MONTHLY 4");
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
