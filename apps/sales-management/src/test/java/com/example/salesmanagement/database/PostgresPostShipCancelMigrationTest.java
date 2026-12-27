package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 出荷後キャンセルの記録の表を足す移行（Bolt 111-3b）。移行の前の注文は変わらず、表は 1 注文に 1 行だけ書ける。
 */
@Tag("postgres")
class PostgresPostShipCancelMigrationTest {

    private static final String 移行の直前 = "20270714090400";
    private static final String 注文の問い合わせ = "SELECT \"ID\", \"EC注文番号\" FROM \"EC注文データ\" ORDER BY \"ID\"";

    @Test
    void 移行の前後で注文が変わらず_表は1注文に1行だけ書ける() {
        String url = SalesDatabase.移行前のDB("postshipcancel", 移行の直前);
        JdbcTemplate jdbc = SalesDatabase.所有者のJdbc(url);
        jdbc.update("INSERT INTO \"EC注文データ\" (\"EC注文番号\", \"注文日時\", \"配送先\", \"作成者\", \"更新者\")"
                + " VALUES ('EC-PSC-1', TIMESTAMP '2045-01-01 10:00:00', '東京都千代田区1-1', 't', 't')");
        List<Map<String, Object>> 前 = jdbc.queryForList(注文の問い合わせ);

        SalesDatabase.migrate(url);

        assertThat(jdbc.queryForList(注文の問い合わせ)).isEqualTo(前).hasSize(1);
        String 追記 = "INSERT INTO \"EC出荷後キャンセルデータ\" (\"EC注文ID\", \"受信日時\", \"作成者\", \"更新者\")"
                + " SELECT \"ID\", TIMESTAMP '2045-01-02 10:00:00', 't', 't'"
                + " FROM \"EC注文データ\" WHERE \"EC注文番号\" = 'EC-PSC-1'";
        jdbc.update(追記);
        assertThatThrownBy(() -> jdbc.update(追記)).isInstanceOf(Exception.class);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"EC出荷後キャンセルデータ\"", Long.class)).isOne();
    }
}
