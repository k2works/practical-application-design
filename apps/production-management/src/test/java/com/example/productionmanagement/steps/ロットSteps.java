package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;

public class ロットSteps {

    private static final String 不足数の画面 = "/order-balance";

    @Autowired
    private 画面の操作 画面;

    private HttpResponse<String> 応答;

    @ならば("「{}」の不足数は {int} 個である")
    public void 不足数を確かめる(String 製品名, int 不足数) throws IOException, InterruptedException {
        String 数の列 = "\\s*<td>(\\d+)</td>";
        Matcher 行 = 探す("<td>\\S+ " + Pattern.quote(製品名) + "</td>" + 数の列.repeat(3), 画面.開く(不足数の画面).body());

        assertThat(行.group(3)).isEqualTo(String.valueOf(不足数));
    }

    @もし("「{}」の不足分からロットを作る")
    public void 不足分からロットを作る(String 製品名) throws IOException, InterruptedException {
        Matcher 行 = 探す("<td>(SO-[^<]+)</td>\\s*<td>(\\d+)</td>\\s*<td>\\S+ " + Pattern.quote(製品名) + "</td>",
                画面.開く(不足数の画面).body());

        応答 = 画面.送信する(不足数の画面, "/production-lots", Map.of("order", 行.group(1), "line", 行.group(2)));
    }

    @ならば("プレス加工、組付、仕上の工程を持つロットができる")
    public void 三つの工程を持つロットができる() {
        assertThat(応答.body()).containsPattern("LT-\\d{8}-\\d{3,} を作りました")
                .contains("1. プレス加工、2. 製品部品組付、3. 製品仕上");
    }

    private static Matcher 探す(String 形, String 本文) {
        Matcher 見つけた行 = Pattern.compile(形).matcher(本文);
        assertThat(見つけた行.find()).as("画面にある行: " + 形).isTrue();
        return 見つけた行;
    }
}
