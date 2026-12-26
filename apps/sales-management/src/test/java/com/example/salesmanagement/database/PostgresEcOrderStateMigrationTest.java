package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * EC 注文の状態の履歴表を作り直す移行（Bolt 110-3。承認済み）。移行の前の形に行を仕込み、移行を流して、
 * 履歴の件数と、注文ごとの最後の状態が変わらないこと、新しい状態を書けることを確かめる。配備の前にも同じことを確かめる。
 */
@Tag("postgres")
class PostgresEcOrderStateMigrationTest {

    private static final String 移行の直前 = "20270713091200";
    private static final String 件数の問い合わせ = "SELECT count(*) FROM \"EC注文状態履歴データ\"";
    private static final String 最後の状態の問い合わせ = "SELECT o.\"EC注文番号\" AS 番号, ("
            + "SELECT s.\"状態\" FROM \"EC注文状態履歴データ\" s WHERE s.\"EC注文ID\" = o.\"ID\" ORDER BY s.\"ID\" DESC LIMIT 1)"
            + " AS 状態 FROM \"EC注文データ\" o ORDER BY o.\"EC注文番号\"";

    @Test
    void 移行の前後で_履歴の件数と注文ごとの最後の状態が変わらず_新しい状態が書ける() {
        String url = SalesDatabase.移行前のDB("ecstate", 移行の直前);
        JdbcTemplate jdbc = SalesDatabase.所有者のJdbc(url);
        注文を仕込む(jdbc, "EC-MIG-1", "保留", "取込済", "顧客確定", "取込済", "顧客確定");
        注文を仕込む(jdbc, "EC-MIG-2", "取込済");
        注文を仕込む(jdbc, "EC-MIG-3", "保留", "キャンセル");
        Long 件数 = jdbc.queryForObject(件数の問い合わせ, Long.class);
        List<Map<String, Object>> 最後の状態 = jdbc.queryForList(最後の状態の問い合わせ);

        SalesDatabase.migrate(url);

        assertThat(jdbc.queryForObject(件数の問い合わせ, Long.class)).isEqualTo(件数).isEqualTo(8L);
        assertThat(jdbc.queryForList(最後の状態の問い合わせ)).isEqualTo(最後の状態);
        jdbc.update("INSERT INTO \"EC注文状態履歴データ\" (\"EC注文ID\", \"状態\", \"作成者\", \"更新者\")"
                + " SELECT \"ID\", '引当済', 't', 't' FROM \"EC注文データ\" WHERE \"EC注文番号\" = 'EC-MIG-2'");
        assertThat(jdbc.queryForObject("SELECT s.\"状態\" FROM \"EC注文状態履歴データ\" s"
                + " JOIN \"EC注文データ\" o ON o.\"ID\" = s.\"EC注文ID\" WHERE o.\"EC注文番号\" = 'EC-MIG-2'"
                + " ORDER BY s.\"ID\" DESC LIMIT 1", String.class)).isEqualTo("引当済");
        assertThat(jdbc.queryForObject("SELECT obj_description('\"EC注文状態履歴データ\"'::regclass)", String.class))
                .endsWith("[append-only]");
    }

    private static void 注文を仕込む(JdbcTemplate jdbc, String 番号, String... 状態の流れ) {
        jdbc.update("INSERT INTO \"EC注文データ\" (\"EC注文番号\", \"注文日時\", \"配送先\", \"作成者\", \"更新者\")"
                + " VALUES (?, TIMESTAMP '2045-01-01 10:00:00', '東京都千代田区1-1', 't', 't')", 番号);
        for (String 状態 : 状態の流れ) {
            jdbc.update("INSERT INTO \"EC注文状態履歴データ\" (\"EC注文ID\", \"状態\", \"作成者\", \"更新者\")"
                    + " SELECT \"ID\", ?, 't', 't' FROM \"EC注文データ\" WHERE \"EC注文番号\" = ?", 状態, 番号);
        }
    }
}
