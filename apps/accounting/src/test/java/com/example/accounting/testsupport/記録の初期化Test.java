package com.example.accounting.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 受け入れシナリオの前に、記録が移行の直後に戻る。 */
@SpringBootTest
@ActiveProfiles("dev")
class 記録の初期化Test {

    private static final String 監査 = "'test', 'test'";
    private static final List<String> 足す記録 = List.of("""
                INSERT INTO "製品系列マスタ" ("製品系列コード", "製品系列名", "作成者", "更新者")
                VALUES ('F-01', '見本', <監査>)""", """
                INSERT INTO "製品マスタ" ("製品コード", "製品名", "製品系列コード", "作成者", "更新者")
                VALUES ('P-001', '見本', 'F-01', <監査>)""", """
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                VALUES ('C-001', '見本', 'その他', <監査>)""", """
                INSERT INTO "会計年度マスタ" ("決算期", "開始日", "終了日", "会計年度状態", "作成者", "更新者")
                VALUES (2027, DATE '2027-04-01', DATE '2028-03-31', '稼働中', <監査>)""", """
                INSERT INTO "会計期間マスタ" ("決算期", "月度", "開始日", "終了日", "会計期間状態", "作成者", "更新者")
                VALUES (2027, 1, DATE '2027-04-01', DATE '2027-04-30', '記帳可', <監査>)""", """
                INSERT INTO "会計期間履歴データ" ("決算期", "月度", "締め操作", "利用者ID", "操作日時", "作成者")
                SELECT 2027, 1, '申請', MIN("利用者ID"), CURRENT_TIMESTAMP, 'test' FROM "利用者マスタ\"""", """
                INSERT INTO "勘定科目マスタ" ("勘定科目コード", "勘定科目名", "勘定科目略名", "BSPL区分", "貸借区分",
                    "取引要素区分", "集計区分", "表示順", "作成者", "更新者")
                VALUES ('11410', '売掛金', '売掛金', 'BS', '借方', '資産', '計上科目', 11410, <監査>)""", """
                INSERT INTO "勘定科目構成マスタ" ("勘定科目コード", "勘定科目パス", "作成者", "更新者")
                VALUES ('11410', '10000~11410', <監査>)""", """
                INSERT INTO "仕訳" ("起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
                    "決算仕訳フラグ", "入力者ID", "作成者", "更新者")
                SELECT DATE '2027-04-10', DATE '2027-04-10', 2027, 1, '通常', '下書き', '見本', 0,
                    MIN("利用者ID"), <監査> FROM "利用者マスタ\"""", """
                INSERT INTO "仕訳明細" ("仕訳ID", "仕訳行番号", "作成者", "更新者")
                SELECT MAX("ID"), 1, <監査> FROM "仕訳\"""", """
                INSERT INTO "仕訳貸借明細" ("仕訳ID", "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "仕訳金額",
                    "課税取引コード", "消費税率", "作成者", "更新者")
                SELECT MAX("ID"), 1, '借方', '11410', 1, '99', 0, <監査> FROM "仕訳\"""", """
                INSERT INTO "月次勘定科目残高" ("決算期", "月度", "勘定科目コード", "決算仕訳フラグ", "作成者", "更新者")
                VALUES (2027, 1, '11410', 0, <監査>)""", """
                INSERT INTO "採番履歴データ" ("採番コード", "採番キー", "最終番号", "作成者", "更新者")
                VALUES ('JOURNAL', '2027', 1, <監査>)""", """
                INSERT INTO "変更ログ" ("テーブル名", "レコードキー", "操作種別", "操作日時", "操作者", "作成者", "更新者")
                VALUES ('勘定科目マスタ', '11410', 'INSERT', CURRENT_TIMESTAMP, 'test', <監査>)""", """
                INSERT INTO "監査ログデータ" ("ログインID", "操作", "結果", "変更ログID", "操作日時", "作成者", "更新者")
                SELECT 'test', '登録', '成功', MAX("ログID"), CURRENT_TIMESTAMP, <監査> FROM "変更ログ\"""");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 足した記録だけが消えて_すべての表が元の件数に戻る() {
        Map<String, Integer> 移行の直後 = 件数();

        足す記録.forEach(sql -> jdbcTemplate.update(sql.replace("<監査>", 監査)));
        assertThat(件数()).isNotEqualTo(移行の直後);

        記録の初期化.戻す(jdbcTemplate);

        assertThat(件数()).isEqualTo(移行の直後);
    }

    private Map<String, Integer> 件数() {
        Map<String, Integer> 表ごとの件数 = new LinkedHashMap<>();
        jdbcTemplate.queryForList(
                        "SELECT table_name FROM information_schema.tables"
                                + " WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name",
                        String.class)
                .forEach(表 -> 表ごとの件数.put(
                        表, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class)));
        assertThat(表ごとの件数).containsKey("仕訳");
        return 表ごとの件数;
    }
}
