package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 売上の発生元を「伝票の種別と番号」に移す移行（ADR-016、IT23 Bolt 89-1）。移行の前の形に行を仕込み、移行を流す。 */
@Tag("postgres")
class PostgresSalesOriginMigrationTest {

    private static final String 移行の直前 = "20270703090000";
    private static final String 売上の見出しの列 = "(\"売上番号\", \"売上日\", \"販路\", \"伝票区分\", %s \"担当者コード\","
            + " \"売上金額\", \"消費税額\", \"売上合計\", \"ステータス\", \"作成者\", \"更新者\")";

    @Test
    void 店頭販売の売上は_種別と店頭販売番号を持ち_赤伝は空で_古い3列は外れる() {
        String url = SalesDatabase.移行前のDB("salesorigin", 移行の直前);
        JdbcTemplate jdbc = SalesDatabase.所有者のJdbc(url);
        販売を仕込む(jdbc, "TS-ORIGIN-1");
        通常の売上を仕込む(jdbc, "S-ORIGIN-1", "TS-ORIGIN-1");
        赤伝を仕込む(jdbc, "S-ORIGIN-R", "S-ORIGIN-1");

        SalesDatabase.migrate(url);

        assertThat(jdbc.queryForObject(
                "SELECT CAST(\"発生元の伝票種別\" AS VARCHAR) || ':' || \"発生元の伝票番号\" || ':' || \"更新者\""
                        + " FROM \"売上データ\" WHERE \"売上番号\" = 'S-ORIGIN-1'", String.class))
                .isEqualTo("店頭販売:TS-ORIGIN-1:migration:V20270704090100");
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"売上データ\" WHERE \"売上番号\" = 'S-ORIGIN-R'"
                        + " AND \"発生元の伝票種別\" IS NULL AND \"発生元の伝票番号\" IS NULL AND \"更新者\" = 't'",
                Long.class)).isEqualTo(1L);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.columns WHERE table_name = '売上データ'"
                        + " AND column_name IN ('店頭販売ID', '受注ID', '出荷ID')", Long.class)).isZero();
    }

    private static void 販売を仕込む(JdbcTemplate jdbc, String 番号) {
        jdbc.update("INSERT INTO \"店頭販売データ\" (\"店頭販売番号\", \"販売日\", \"販売日時\", \"担当者コード\","
                + " \"販売金額\", \"消費税額\", \"販売合計\", \"確定要求ID\", \"後入力\", \"作成者\", \"更新者\")"
                + " VALUES (?, DATE '2045-01-01', TIMESTAMP '2045-01-01 10:00:00', 'EMP-002', 800, 64, 864,"
                + " gen_random_uuid(), FALSE, 't', 't')", 番号);
    }

    private static void 通常の売上を仕込む(JdbcTemplate jdbc, String 売上番号, String 販売番号) {
        jdbc.update("INSERT INTO \"売上データ\" " + 売上の見出しの列.formatted("\"店頭販売ID\",")
                + " SELECT ?, DATE '2045-01-01', CAST('直営小売' AS \"販路\"), CAST('通常' AS \"伝票区分\"), \"ID\","
                + " 'EMP-002', 800, 64, 864, CAST('計上済' AS \"売上ステータス\"), 't', 't'"
                + " FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", 売上番号, 販売番号);
    }

    private static void 赤伝を仕込む(JdbcTemplate jdbc, String 売上番号, String 元の売上番号) {
        jdbc.update("INSERT INTO \"売上データ\" " + 売上の見出しの列.formatted("\"元伝票番号\",")
                + " VALUES (?, DATE '2045-01-02', CAST('直営小売' AS \"販路\"), CAST('赤伝' AS \"伝票区分\"), ?,"
                + " 'EMP-002', -800, -64, -864, CAST('計上済' AS \"売上ステータス\"), 't', 't')", 売上番号, 元の売上番号);
    }
}
