package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** 復元した DB の確認（ops/sql/verify_restore.sql）が、壊れた DB を見つける。 */
@Tag("postgres")
@Timeout(60)
class 復元の確認Test {

    private static final Path 確認の手順 = Path.of("..", "..", "ops", "sql", "verify_restore.sql");

    private Connection connection;

    @BeforeEach
    void 所有者でつなぐ() throws SQLException {
        connection = AccountingDatabase.connectAsOwner();
        connection.setAutoCommit(false);
        実行する("""
                INSERT INTO "会計年度マスタ" ("決算期", "開始日", "終了日", "会計年度状態", "作成者", "更新者")
                VALUES (2099, DATE '2099-04-01', DATE '2100-03-31', '稼働中', 'test', 'test')""");
        実行する("""
                INSERT INTO "会計期間マスタ" ("決算期", "月度", "開始日", "終了日", "会計期間状態", "作成者", "更新者")
                VALUES (2099, 1, DATE '2099-04-01', DATE '2099-04-30', '記帳可', 'test', 'test')""");
    }

    @AfterEach
    void 取り消す() throws SQLException {
        connection.rollback();
        connection.close();
    }

    @Test
    void 仕訳と月次残高が合っていれば_終わる() throws SQLException {
        確定した仕訳を作る("通常", "10000");
        残高を作る(100);

        assertThatCode(this::確認する).doesNotThrowAnyException();
    }

    /** 期首残高の仕訳は、借方と貸方の合計には入らず、月初残高に入る。 */
    @Test
    void 期首残高が月初残高に入っていれば_終わる() throws SQLException {
        確定した仕訳を作る("期首残高", "30000");
        月初残高を作る(100, 100);

        assertThatCode(this::確認する).doesNotThrowAnyException();
    }

    @Test
    void 期首残高が月初残高に無ければ_失敗する() throws SQLException {
        確定した仕訳を作る("期首残高", "30000");

        assertThatThrownBy(this::確認する).hasMessageContaining("月初残高と期首残高の仕訳が一致しない");
    }

    @Test
    void 月初残高の額が期首残高の仕訳と違えば_失敗する() throws SQLException {
        確定した仕訳を作る("期首残高", "30000");
        月初残高を作る(100, 99);

        assertThatThrownBy(this::確認する).hasMessageContaining("月初残高と期首残高の仕訳が一致しない");
    }

    @Test
    void 月次残高が仕訳の合計と違えば_失敗する() throws SQLException {
        確定した仕訳を作る("通常", "10000");
        残高を作る(99);

        assertThatThrownBy(this::確認する).hasMessageContaining("月次残高と仕訳の合計が一致しない");
    }

    @Test
    void 仕訳番号に欠番があれば_失敗する() throws SQLException {
        確定した仕訳を作る("通常", "10000");
        残高を作る(100);
        実行する("UPDATE \"採番履歴データ\" SET \"最終番号\" = 2 WHERE \"採番キー\" = '2099'");

        assertThatThrownBy(this::確認する).hasMessageContaining("仕訳番号と採番が一致しない");
    }

    @Test
    void 採番の記録が無ければ_失敗する() throws SQLException {
        確定した仕訳を作る("通常", "10000");
        残高を作る(100);
        実行する("DELETE FROM \"採番履歴データ\" WHERE \"採番キー\" = '2099'");

        assertThatThrownBy(this::確認する).hasMessageContaining("仕訳番号と採番が一致しない");
    }

    @Test
    void アプリケーションが監査ログを書き換えられれば_失敗する() throws SQLException {
        実行する("GRANT UPDATE ON \"監査ログデータ\" TO " + AccountingDatabase.APP_USER);

        assertThatThrownBy(this::確認する).hasMessageContaining("監査ログを書き換えられます");
    }

    private void 確定した仕訳を作る(String 区分, String 貸方の科目) throws SQLException {
        実行する("""
                INSERT INTO "仕訳" ("ID", "起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
                    "決算仕訳フラグ", "入力者ID", "作成者", "更新者")
                SELECT -1, DATE '2099-04-10', DATE '2099-04-10', 2099, 1, '<区分>', '下書き', '見本', 0,
                    MIN("利用者ID"), 'test', 'test' FROM "利用者マスタ\"""".replace("<区分>", 区分));
        実行する("""
                INSERT INTO "仕訳明細" ("仕訳ID", "仕訳行番号", "作成者", "更新者")
                VALUES (-1, 1, 'test', 'test'), (-1, 2, 'test', 'test')""");
        実行する("""
                INSERT INTO "仕訳貸借明細" ("仕訳ID", "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "仕訳金額",
                    "課税取引コード", "消費税率", "作成者", "更新者")
                VALUES (-1, 1, '借方', '10000', 100, '99', 0, 'test', 'test'),
                       (-1, 2, '貸方', '<科目>', 100, '99', 0, 'test', 'test')""".replace("<科目>", 貸方の科目));
        実行する("""
                UPDATE "仕訳" SET "仕訳状態" = '確定', "仕訳番号" = 'J-2099-000001',
                    "確定者ID" = "入力者ID", "確定日時" = CURRENT_TIMESTAMP WHERE "ID" = -1""");
        実行する("""
                INSERT INTO "採番履歴データ" ("採番コード", "採番キー", "最終番号", "作成者", "更新者")
                VALUES ('JOURNAL', '2099', 1, 'test', 'test')""");
    }

    private void 残高を作る(int 借方) throws SQLException {
        実行する("""
                INSERT INTO "月次勘定科目残高" ("決算期", "月度", "勘定科目コード", "決算仕訳フラグ",
                    "借方金額", "貸方金額", "作成者", "更新者")
                VALUES (2099, 1, '10000', 0, <借方>, 100, 'test', 'test')""".replace("<借方>", String.valueOf(借方)));
    }

    /** 科目の通常の側を正にして持つ。10000 は借方、30000 は貸方の科目。 */
    private void 月初残高を作る(int 資産, int 純資産) throws SQLException {
        実行する("""
                INSERT INTO "月次勘定科目残高" ("決算期", "月度", "勘定科目コード", "決算仕訳フラグ",
                    "月初残高", "作成者", "更新者")
                VALUES (2099, 1, '10000', 0, <資産>, 'test', 'test'), (2099, 1, '30000', 0, <純資産>, 'test', 'test')"""
                .replace("<資産>", String.valueOf(資産)).replace("<純資産>", String.valueOf(純資産)));
    }

    private void 確認する() throws SQLException, IOException {
        実行する(Files.readString(確認の手順));
    }

    private void 実行する(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}
