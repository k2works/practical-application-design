package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class 検査Steps {

    private static final String 検査者 = "WK-DEMO";
    private static final Pattern 在庫数の列 = Pattern.compile("^\\s*<td>(\\d+)</td>");

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private 役割の利用者 利用者;

    @Autowired
    private 計画Steps 計画;

    @Autowired
    private 受注Steps 受注;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @かつ("検査で {int} 個を合格にする")
    public void 検査で合格にする(int 数) throws IOException, InterruptedException {
        String 検査の画面 = "/production-lots/" + 計画.作ったロット() + "/inspection";
        利用者.替わる("品質管理課");

        assertThat(画面.送信する(検査の画面, 検査の画面, Map.of("request", UUID.randomUUID().toString(),
                "passed", String.valueOf(数), "failed", "0", "inspector", 検査者)).body())
                .contains("合格した " + 数 + " 個を製品在庫に計上しました");
        利用者.替わる("生産管理課");
    }

    @ならば("製品在庫は {int} 個である")
    public void 製品在庫を確かめる(int 数) throws IOException, InterruptedException {
        String[] 製品の行 = 画面.開く("/stocks").body().split("<td>" + 受注した製品() + " [^<]*</td>");
        assertThat(製品の行).as("製品在庫にある製品").hasSize(2);
        Matcher 在庫数 = 在庫数の列.matcher(製品の行[1]);

        assertThat(在庫数.find()).isTrue();
        assertThat(在庫数.group(1)).isEqualTo(String.valueOf(数));
    }

    /** 受注の一覧の画面は Bolt 7 で作る。それまでは、DB で確かめる。 */
    @ならば("受注明細は「{}」である")
    public void 受注明細の状態を確かめる(String 状態) {
        assertThat(jdbcTemplate.queryForObject("""
                SELECT CAST("ステータス" AS VARCHAR) FROM "受注明細データ" WHERE "受注番号" = ?""", String.class,
                受注.登録した受注番号())).isEqualTo(状態);
    }

    private String 受注した製品() {
        return jdbcTemplate.queryForObject("""
                SELECT "品目コード" FROM "受注明細データ" WHERE "受注番号" = ?""", String.class, 受注.登録した受注番号());
    }
}
