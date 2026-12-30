package com.example.accounting.database;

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

/** IT1 の表の初期データと制約が、H2 と PostgreSQL で同じであることを確かめる（データモデル 3〜5 章）。 */
interface 初期データと制約の契約 {

    String 会計年度 = """
            INSERT INTO "会計年度マスタ" ("決算期", "開始日", "終了日", "会計年度状態", "作成者", "更新者")
            VALUES (2099, DATE '2099-04-01', DATE '2100-03-31', '稼働中', 'test', 'test')""";
    String 会計期間 = """
            INSERT INTO "会計期間マスタ" ("決算期", "月度", "開始日", "終了日", "会計期間状態", "作成者", "更新者")
            VALUES (2099, <月度>, DATE '2099-04-01', DATE '2099-04-30', '記帳可', 'test', 'test')""";
    String 科目の登録 = """
            INSERT INTO "勘定科目マスタ" ("勘定科目コード", "勘定科目名", "勘定科目略名", "BSPL区分", "貸借区分",
                "取引要素区分", "集計区分", "費用区分", "表示順", "作成者", "更新者")
            VALUES ('99999', '見本', '見本', '<BSPL>', '<貸借>', '<要素>', '計上科目', <費用区分>, 1, 'test', 'test')""";
    String 仕訳の登録 = """
            INSERT INTO "仕訳" ("起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
                "決算仕訳フラグ", "入力者ID", "作成者", "更新者")
            SELECT DATE '2099-04-10', DATE '2099-04-10', 2099, 1, '<区分>', '<状態>', '見本', <フラグ>,
                MIN("利用者ID"), 'test', 'test' FROM "利用者マスタ\"""";
    String 明細 = """
            INSERT INTO "仕訳明細" ("仕訳ID", "仕訳行番号", "作成者", "更新者")
            SELECT MAX("ID"), 1, 'test', 'test' FROM "仕訳\"""";
    String 貸借明細の登録 = """
            INSERT INTO "仕訳貸借明細" ("仕訳ID", "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "仕訳金額",
                "課税取引コード", "消費税率", "作成者", "更新者")
            SELECT MAX("ID"), 1, '借方', '<科目>', <金額>, '99', 0, 'test', 'test' FROM "仕訳\"""";

    Connection 接続する() throws SQLException;

    @Test
    default void 利用者は経理担当者と管理部門の責任者() throws SQLException {
        assertThat(一覧("""
                SELECT "ログインID", "役割", "利用者状態", "初回設定済" FROM "利用者マスタ" ORDER BY "利用者ID\""""))
                .containsExactly("keiri/経理担当者/有効/true", "sekinin/管理部門の責任者/有効/true");
    }

    @Test
    default void 税区分は設計の一覧のとおり() throws SQLException {
        assertThat(一覧("""
                SELECT "課税取引コード", "消費税区分", "取引種別", "税率", "控除割合"
                FROM "課税取引マスタ" ORDER BY "表示順", "課税取引コード\""""))
                .containsExactly("10/課税/売上/10/100", "01/課税/売上/1/100", "08/課税/売上/8/100", "80/非課税/売上/0/null",
                        "00/免税/売上/0/null", "11/課税/仕入/10/100", "02/課税/仕入/1/100", "09/課税/仕入/8/100",
                        "12/課税/仕入/10/80", "16/課税/仕入/10/70", "13/課税/仕入/10/50", "14/課税/仕入/8/80",
                        "17/課税/仕入/8/70", "15/課税/仕入/8/50", "18/課税/仕入/1/70", "19/課税/仕入/1/50",
                        "20/不課税/対象外/0/null",
                        "99/対象外/対象外/0/null");
    }

    @Test
    default void 勘定科目は見出しだけで_パスを持つ() throws SQLException {
        assertThat(一覧("""
                SELECT k."勘定科目コード", k."勘定科目名", k."取引要素区分", k."貸借区分", k."集計区分", p."勘定科目パス"
                FROM "勘定科目マスタ" k JOIN "勘定科目構成マスタ" p ON p."勘定科目コード" = k."勘定科目コード"
                ORDER BY k."表示順\""""))
                .containsExactly("10000/資産/資産/借方/見出科目/10000", "11000/流動資産/資産/借方/見出科目/10000~11000",
                        "12000/固定資産/資産/借方/見出科目/10000~12000", "20000/負債/負債/貸方/見出科目/20000",
                        "21000/流動負債/負債/貸方/見出科目/20000~21000", "22000/固定負債/負債/貸方/見出科目/20000~22000",
                        "30000/純資産/資本/貸方/見出科目/30000", "40000/収益/収益/貸方/見出科目/40000",
                        "50000/原価/費用/借方/見出科目/50000", "60000/販売費及び一般管理費/費用/借方/見出科目/60000",
                        "70000/営業外収益/収益/貸方/見出科目/70000", "80000/営業外費用/費用/借方/見出科目/80000",
                        "91000/特別利益/収益/貸方/見出科目/91000", "92000/特別損失/費用/借方/見出科目/92000",
                        "93000/法人税等/費用/借方/見出科目/93000");
    }

    @Test
    default void 採番の定義がそろっている() throws SQLException {
        assertThat(一覧("""
                SELECT "採番コード", "プレフィックス", "採番形式", "桁数" FROM "採番マスタ" ORDER BY "採番コード\""""))
                .containsExactly("IMPORT/IM/MONTHLY/3", "JOURNAL/J/YEARLY/6", "PARTNER/C/SEQUENTIAL/4",
                        "PRODUCT/P/SEQUENTIAL/3", "PRODUCT_LINE/F/SEQUENTIAL/2");
    }

    @Test
    default void 正しい会計年度と科目と仕訳は登録できる() throws SQLException {
        assertThat(順に実行する(会計年度, 期間(12), 期間(1), 科目("BS", "借方", "資産", null),
                仕訳("通常", "下書き", 0), 明細, 貸借明細("99999", 1))).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource({
        "BS, 借方, 資産, 変動費",
        "PL, 借方, 費用, ",
        "PL, 借方, 資産, ",
        "BS, 貸方, 資産, "
    })
    default void 区分の組み合わせが合わない科目は登録できない(String bspl, String 貸借, String 要素, String 費用区分) {
        制約に違反する(科目(bspl, 貸借, 要素, 費用区分));
    }

    @ParameterizedTest
    @CsvSource({"0", "13"})
    default void 月度は1から12まで(int 月度) {
        制約に違反する(会計年度, 期間(月度));
    }

    @ParameterizedTest
    @CsvSource({
        "通常, 確定, 0",
        "通常, 下書き, 1",
        "決算整理, 下書き, 0"
    })
    default void 番号のない確定と_区分に合わない決算仕訳フラグは登録できない(String 区分, String 状態, int フラグ) {
        制約に違反する(会計年度, 期間(1), 仕訳(区分, 状態, フラグ));
    }

    @ParameterizedTest
    @CsvSource({"10000, 0", "10000, -1", "12345, 1"})
    default void 金額が1円未満か_存在しない科目の明細は登録できない(String 科目コード, int 金額) {
        制約に違反する(会計年度, 期間(1), 仕訳("通常", "下書き", 0), 明細, 貸借明細(科目コード, 金額));
    }

    @Test
    default void 会計期間のない仕訳は登録できない() {
        制約に違反する(会計年度, 仕訳("通常", "下書き", 0));
    }

    @ParameterizedTest
    @CsvSource({"T123", "X1234567890123", "T12345678901AB"})
    default void 登録番号はTと13桁の数字(String 登録番号) {
        制約に違反する("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分",
                    "適格請求書発行事業者登録番号", "作成者", "更新者")
                VALUES ('C-9999', '見本', '仕入先', '<番号>', 'test', 'test')""".replace("<番号>", 登録番号));
    }

    @Test
    default void 正しい登録番号の取引先は登録できる() throws SQLException {
        assertThat(順に実行する("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分",
                    "適格請求書発行事業者登録番号", "作成者", "更新者")
                VALUES ('C-9999', '見本', '仕入先', 'T1234567890123', 'test', 'test')""")).isEqualTo(1);
    }

    private static String 期間(int 月度) {
        return 会計期間.replace("<月度>", String.valueOf(月度));
    }

    private static String 科目(String bspl, String 貸借, String 要素, String 費用区分) {
        return 科目の登録.replace("<BSPL>", bspl).replace("<貸借>", 貸借).replace("<要素>", 要素)
                .replace("<費用区分>", 費用区分 == null ? "NULL" : "'" + 費用区分 + "'");
    }

    private static String 仕訳(String 区分, String 状態, int フラグ) {
        return 仕訳の登録.replace("<区分>", 区分).replace("<状態>", 状態).replace("<フラグ>", String.valueOf(フラグ));
    }

    private static String 貸借明細(String 科目コード, int 金額) {
        return 貸借明細の登録.replace("<科目>", 科目コード).replace("<金額>", String.valueOf(金額));
    }

    /** SQLSTATE の分類 23 は、CHECK・外部キー・一意などの制約の違反を表す。 */
    private void 制約に違反する(String... 文) {
        assertThatThrownBy(() -> 順に実行する(文)).isInstanceOfSatisfying(SQLException.class,
                e -> assertThat(e.getSQLState()).startsWith("23"));
    }

    /** 記録を残さないように、最後に取り消す。最後の文の件数を返す。 */
    private int 順に実行する(String... 文) throws SQLException {
        try (Connection connection = 接続する(); Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                int 件数 = 0;
                for (String sql : 文) {
                    件数 = statement.executeUpdate(sql);
                }
                return 件数;
            } finally {
                connection.rollback();
                connection.setAutoCommit(true);
            }
        }
    }

    private List<String> 一覧(String sql) throws SQLException {
        try (Connection connection = 接続する();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            List<String> 行の一覧 = new ArrayList<>();
            int 列数 = rows.getMetaData().getColumnCount();
            while (rows.next()) {
                List<String> 値 = new ArrayList<>();
                for (int i = 1; i <= 列数; i++) {
                    値.add(String.valueOf(rows.getObject(i)));
                }
                行の一覧.add(String.join("/", 値));
            }
            return 行の一覧;
        }
    }
}
