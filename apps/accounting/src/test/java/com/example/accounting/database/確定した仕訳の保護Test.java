package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 確定した仕訳は、直接の SQL でも、DB の所有者でも変えられない（データモデル 7.5、ADR-002）。 */
@Tag("postgres")
@Timeout(60)
class 確定した仕訳の保護Test {

    private static final String 変更の拒否 = "23001";
    private static final String 条件の違反 = "23514";
    private static final List<String> 準備 = List.of("""
            INSERT INTO "会計年度マスタ" ("決算期", "開始日", "終了日", "会計年度状態", "作成者", "更新者")
            VALUES (2099, DATE '2099-04-01', DATE '2100-03-31', '稼働中', 'test', 'test')""", """
            INSERT INTO "会計期間マスタ" ("決算期", "月度", "開始日", "終了日", "会計期間状態", "作成者", "更新者")
            VALUES (2099, 1, DATE '2099-04-01', DATE '2099-04-30', '記帳可', 'test', 'test')""", """
            INSERT INTO "仕訳" ("ID", "起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
                "決算仕訳フラグ", "入力者ID", "作成者", "更新者")
            SELECT id, DATE '2099-04-10', DATE '2099-04-10', 2099, 1, '通常', '下書き', '見本', 0,
                MIN("利用者ID"), 'test', 'test'
            FROM "利用者マスタ", (VALUES (-1), (-2)) AS v(id) GROUP BY id""", """
            INSERT INTO "仕訳明細" ("仕訳ID", "仕訳行番号", "作成者", "更新者")
            VALUES (-1, 1, 'test', 'test'), (-1, 2, 'test', 'test'), (-1, 3, 'test', 'test'),
                   (-2, 1, 'test', 'test'), (-2, 2, 'test', 'test')""",
            貸借明細(-1, 1, "借方", 100), 貸借明細(-1, 2, "貸方", 100),
            貸借明細(-2, 1, "借方", 100), 貸借明細(-2, 2, "貸方", 100));

    private Connection connection;

    @BeforeEach
    void 下書きを2件用意する() throws SQLException {
        connection = AccountingDatabase.connectAsOwner();
        connection.setAutoCommit(false);
        for (String sql : 準備) {
            実行する(sql);
        }
    }

    @AfterEach
    void 取り消す() throws SQLException {
        connection.rollback();
        connection.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "UPDATE \"仕訳\" SET \"摘要\" = '書き換え' WHERE \"ID\" = -1",
        "UPDATE \"仕訳\" SET \"仕訳状態\" = '下書き', \"仕訳番号\" = NULL, \"確定者ID\" = NULL, \"確定日時\" = NULL"
                + " WHERE \"ID\" = -1",
        "DELETE FROM \"仕訳\" WHERE \"ID\" = -1",
        "UPDATE \"仕訳明細\" SET \"行摘要\" = '書き換え' WHERE \"仕訳ID\" = -1",
        "DELETE FROM \"仕訳明細\" WHERE \"仕訳ID\" = -1",
        "INSERT INTO \"仕訳明細\" (\"仕訳ID\", \"仕訳行番号\", \"作成者\", \"更新者\") VALUES (-1, 4, 'x', 'x')",
        "UPDATE \"仕訳貸借明細\" SET \"仕訳金額\" = 1 WHERE \"仕訳ID\" = -1",
        "UPDATE \"仕訳貸借明細\" SET \"仕訳ID\" = -2, \"仕訳行番号\" = 1, \"仕訳行貸借区分\" = '貸方'"
                + " WHERE \"仕訳ID\" = -1 AND \"仕訳行番号\" = 2",
        "UPDATE \"仕訳貸借明細\" SET \"仕訳ID\" = -1, \"仕訳行番号\" = 3 WHERE \"仕訳ID\" = -2 AND \"仕訳行番号\" = 2",
        "DELETE FROM \"仕訳貸借明細\" WHERE \"仕訳ID\" = -1"
    })
    void 確定した仕訳と明細は_変更も削除も追加もできない(String sql) throws SQLException {
        実行する(確定(-1));

        断られる(sql, 変更の拒否);
    }

    @Test
    void 確定した仕訳に貸借明細を足せない() throws SQLException {
        実行する(確定(-1));

        断られる(貸借明細(-1, 3, "借方", 1), 変更の拒否);
    }

    @Test
    void 下書きを経ずに_確定の状態で登録できない() {
        断られる("""
                INSERT INTO "仕訳" ("仕訳番号", "起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
                    "決算仕訳フラグ", "入力者ID", "確定者ID", "確定日時", "作成者", "更新者")
                SELECT 'J-2099-000009', DATE '2099-04-10', DATE '2099-04-10', 2099, 1, '通常', '確定', '見本', 0,
                    MIN("利用者ID"), MIN("利用者ID"), CURRENT_TIMESTAMP, 'test', 'test' FROM "利用者マスタ\"""",
                変更の拒否);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            UPDATE "仕訳貸借明細" SET "仕訳金額" = 99 WHERE "仕訳ID" = -1 AND "仕訳行番号" = 2
            DELETE FROM "仕訳貸借明細" WHERE "仕訳ID" = -1 AND "仕訳行番号" = 2
            DELETE FROM "仕訳貸借明細" WHERE "仕訳ID" = -1
            """)
    void 貸借が一致しないか_明細のない下書きは確定に変えられない(String 下書きの変更) throws SQLException {
        実行する(下書きの変更);

        断られる(確定(-1), 条件の違反);
    }

    @Test
    void 下書きは_変更も削除もできる() {
        assertThatCode(() -> {
            実行する("UPDATE \"仕訳\" SET \"摘要\" = '書き換え' WHERE \"ID\" = -1");
            実行する("UPDATE \"仕訳貸借明細\" SET \"仕訳金額\" = 1 WHERE \"仕訳ID\" = -1");
            実行する(確定(-2));
            実行する("DELETE FROM \"仕訳\" WHERE \"ID\" = -1");
        }).doesNotThrowAnyException();
    }

    /** 確定が終わる前に始まった明細の追加は、確定を待ってから断られる。 */
    @Test
    void 確定と同時に明細を足しても_確定した仕訳は変わらない() throws Exception {
        connection.commit();
        try (Connection ほか = AccountingDatabase.connectAsOwner(); Statement 追加 = ほか.createStatement();
                ExecutorService 実行 = Executors.newSingleThreadExecutor()) {
            実行する(確定(-1));
            Future<Integer> 結果 = 実行.submit(() -> 追加.executeUpdate(貸借明細(-1, 3, "借方", 1)));
            assertThatThrownBy(() -> 結果.get(1, TimeUnit.SECONDS)).isInstanceOf(TimeoutException.class);
            connection.commit();

            assertThatThrownBy(() -> 結果.get(10, TimeUnit.SECONDS)).cause().isInstanceOfSatisfying(
                    SQLException.class, e -> assertThat(e.getSQLState()).isEqualTo(変更の拒否));
        } finally {
            connection.rollback();
            AccountingDatabase.記録を戻す();
        }
    }

    private void 断られる(String sql, String 理由) {
        assertThatThrownBy(() -> 実行する(sql)).isInstanceOfSatisfying(SQLException.class,
                e -> assertThat(e.getSQLState()).isEqualTo(理由));
    }

    private void 実行する(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static String 確定(int 番号) {
        return """
                UPDATE "仕訳" SET "仕訳状態" = '確定', "仕訳番号" = 'J-2099-00000' || abs("ID"),
                    "確定者ID" = "入力者ID", "確定日時" = CURRENT_TIMESTAMP WHERE "ID" = <番号>"""
                .replace("<番号>", String.valueOf(番号));
    }

    private static String 貸借明細(int 番号, int 行, String 側, int 金額) {
        return """
                INSERT INTO "仕訳貸借明細" ("仕訳ID", "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "仕訳金額",
                    "課税取引コード", "消費税率", "作成者", "更新者")
                VALUES (<値>, '99', 0, 'test', 'test')""".replace("<値>",
                String.join(", ", String.valueOf(番号), String.valueOf(行), "'" + 側 + "'", "'10000'",
                        String.valueOf(金額)));
    }
}
