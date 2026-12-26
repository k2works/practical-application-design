package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.設備の用意;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class 計画Steps {

    private static final String 設備 = "DEMO";

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private 受注Steps 受注;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final LocalDate 月曜 = LocalDate.now(ZoneId.of("Asia/Tokyo"))
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    private String ロット番号;

    private HttpResponse<String> 応答;

    /** 設備の登録の画面は Bolt 3 で作る。それまでは、DB に直接用意する。 */
    @もし("^不足数 (\\d+) 個のロットを作り、対象週の計画を確定(?:する|している)$")
    public void ロットを作り_計画を確定する(int 数量) throws IOException, InterruptedException {
        設備の用意.工程ごとの設備(jdbcTemplate, 設備);
        String 計画の画面 = "/production-plans/" + 月曜;
        HttpResponse<String> 作成 = 画面.送信する("/order-balance", "/production-lots",
                Map.of("order", 受注.登録した受注番号(), "line", "1"));
        assertThat(作成.body()).contains("<dd>" + 数量 + " 個</dd>");
        ロット番号 = 探す("(LT-\\d{8}-\\d{3,}) を作りました", 作成.body());

        HttpResponse<String> 予定 = 画面.並べて送信する(計画の画面, "/production-lots/" + ロット番号 + "/schedule", Map.of(
                "week", List.of(月曜.toString()),
                "version", List.of(探す("name=\"version\" value=\"(\\d+)\"", ロットの欄(画面.開く(計画の画面).body()))),
                "date", List.of(月曜.toString(), 月曜.plusDays(1).toString(), 月曜.plusDays(2).toString()),
                "machine", List.of(設備 + "-PRESS", 設備 + "-ASM", 設備 + "-FINISH"),
                "order", List.of("", "", "")));
        assertThat(予定.body()).contains(ロット番号 + " の予定を保存しました");

        応答 = 画面.送信する(計画の画面, 計画の画面 + "/confirm", Map.of());
        assertThat(応答.body()).containsPattern("第 \\d+ 版を確定しました");
    }

    @ならば("対象週の計画の版が残り、ロットは「{}」である")
    public void 版が残り_ロットの状態が変わる(String 状態) {
        assertThat(応答.body()).containsPattern("第 \\d+ 版</a></td>");
        assertThat(ロットの欄(応答.body())).contains(状態);
    }

    String 作ったロット() {
        return ロット番号;
    }

    LocalDate 計画した週の月曜() {
        return 月曜;
    }

    private String ロットの欄(String 本文) {
        return 探す("(?s)<section class=\"lot\" aria-label=\"" + ロット番号 + "\">(.*?)</section>", 本文);
    }

    private static String 探す(String 形, String 本文) {
        Matcher 見つけた値 = Pattern.compile(形).matcher(本文);
        assertThat(見つけた値.find()).as("画面にある値: " + 形).isTrue();
        return 見つけた値.group(1);
    }
}
