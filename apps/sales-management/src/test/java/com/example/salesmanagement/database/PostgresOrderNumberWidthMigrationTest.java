package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 注文番号の 2 列を 64 文字に広げる移行（Bolt 111-2b。承認 2026-12-27）。移行の前の形に売上を仕込み、移行を流して、
 * 行が変わらないこと、列が 64 文字になること、一意制約が残ることを確かめる。配備の前にも同じことを確かめる。
 */
@Tag("postgres")
class PostgresOrderNumberWidthMigrationTest {

    private static final String 移行の直前 = "20270714090200";
    private static final String 売上の問い合わせ = "SELECT \"売上番号\", \"発生元の伝票種別\"::text AS 種別, \"発生元の伝票番号\", \"売上合計\""
            + " FROM \"売上データ\" ORDER BY \"売上番号\"";
    private static final String 列の長さの問い合わせ = "SELECT character_maximum_length FROM information_schema.columns"
            + " WHERE table_name = ? AND column_name = ?";

    @Test
    void 移行の前後で_売上の行が変わらず_2列が64文字になり_一意制約が残る() {
        String url = SalesDatabase.移行前のDB("ordernumberwidth", 移行の直前);
        JdbcTemplate jdbc = SalesDatabase.所有者のJdbc(url);
        売上を仕込む(jdbc, "S-WIDTH-1", "TS-WIDTH-1");
        売上を仕込む(jdbc, "S-WIDTH-2", "TS-WIDTH-2");
        var 前 = jdbc.queryForList(売上の問い合わせ);
        assertThat(長さ(jdbc, "引当データ", "呼び出し元の番号")).isEqualTo(30);
        assertThat(長さ(jdbc, "売上データ", "発生元の伝票番号")).isEqualTo(20);

        SalesDatabase.migrate(url);

        assertThat(jdbc.queryForList(売上の問い合わせ)).isEqualTo(前).hasSize(2);
        assertThat(長さ(jdbc, "引当データ", "呼び出し元の番号")).isEqualTo(64);
        assertThat(長さ(jdbc, "売上データ", "発生元の伝票番号")).isEqualTo(64);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM pg_constraint WHERE conrelid = '\"売上データ\"'::regclass"
                + " AND contype = 'u' AND pg_get_constraintdef(oid) LIKE '%発生元の伝票番号%'", Long.class)).isEqualTo(1L);
    }

    private static Integer 長さ(JdbcTemplate jdbc, String 表, String 列) {
        return jdbc.queryForObject(列の長さの問い合わせ, Integer.class, 表, 列);
    }

    private static void 売上を仕込む(JdbcTemplate jdbc, String 売上番号, String 販売番号) {
        jdbc.update("INSERT INTO \"売上データ\" (\"売上番号\", \"売上日\", \"販路\", \"伝票区分\", \"発生元の伝票種別\","
                + " \"発生元の伝票番号\", \"担当者コード\", \"売上金額\", \"消費税額\", \"売上合計\", \"ステータス\", \"作成者\", \"更新者\")"
                + " VALUES (?, DATE '2045-01-01', CAST('直営小売' AS \"販路\"), CAST('通常' AS \"伝票区分\"),"
                + " CAST('店頭販売' AS \"発生元の伝票種別\"), ?, 'EMP-002', 800, 64, 864,"
                + " CAST('計上済' AS \"売上ステータス\"), 't', 't')", 売上番号, 販売番号);
    }
}
