package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 名寄せの行に解除の理由の列を足し、操作「出荷後の統合解除」を管理者に許す移行（Bolt 112-1）。
 * 移行の前の形に名寄せの行を仕込み、移行を流して、行が変わらないこと、理由の列が足されて書けること、許可が入ることを確かめる。
 */
@Tag("postgres")
class PostgresUnmatchReasonMigrationTest {

    private static final String 移行の直前 = "20270714090300";
    private static final String 名寄せの問い合わせ = "SELECT n.\"ID\", o.\"EC注文番号\" AS 番号, n.\"顧客番号\", n.\"種類\""
            + " FROM \"EC顧客名寄せデータ\" n JOIN \"EC注文データ\" o ON o.\"ID\" = n.\"EC注文ID\" ORDER BY n.\"ID\"";

    @Test
    void 移行の前後で_名寄せの行が変わらず_理由の列が足され_管理者だけに許可が入る() {
        String url = SalesDatabase.移行前のDB("unmatchreason", 移行の直前);
        JdbcTemplate jdbc = SalesDatabase.所有者のJdbc(url);
        名寄せを仕込む(jdbc, "EC-UNM-1", "統合", "解除", "統合");
        名寄せを仕込む(jdbc, "EC-UNM-2", "統合");
        List<Map<String, Object>> 前 = jdbc.queryForList(名寄せの問い合わせ);

        SalesDatabase.migrate(url);

        assertThat(jdbc.queryForList(名寄せの問い合わせ)).isEqualTo(前).hasSize(4);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"EC顧客名寄せデータ\" WHERE \"理由\" IS NOT NULL", Long.class))
                .isZero();
        jdbc.update("INSERT INTO \"EC顧客名寄せデータ\" (\"EC注文ID\", \"顧客番号\", \"種類\", \"理由\", \"作成者\", \"更新者\")"
                + " SELECT \"ID\", 'C-1', '解除', ?, 't', 't' FROM \"EC注文データ\" WHERE \"EC注文番号\" = 'EC-UNM-2'",
                "あ".repeat(200));
        assertThat(jdbc.queryForObject("SELECT length(\"理由\") FROM \"EC顧客名寄せデータ\" WHERE \"理由\" IS NOT NULL",
                Integer.class)).isEqualTo(200);
        assertThat(jdbc.queryForList("SELECT \"役割\" FROM \"役割操作権限\" WHERE \"操作\" = '出荷後の統合解除'", String.class))
                .containsExactly("管理者");
    }

    private static void 名寄せを仕込む(JdbcTemplate jdbc, String 番号, String... 種類の流れ) {
        jdbc.update("INSERT INTO \"EC注文データ\" (\"EC注文番号\", \"注文日時\", \"配送先\", \"作成者\", \"更新者\")"
                + " VALUES (?, TIMESTAMP '2045-01-01 10:00:00', '東京都千代田区1-1', 't', 't')", 番号);
        for (String 種類 : 種類の流れ) {
            jdbc.update("INSERT INTO \"EC顧客名寄せデータ\" (\"EC注文ID\", \"顧客番号\", \"種類\", \"作成者\", \"更新者\")"
                    + " SELECT \"ID\", 'C-1', ?, 't', 't' FROM \"EC注文データ\" WHERE \"EC注文番号\" = ?", 種類, 番号);
        }
    }
}
