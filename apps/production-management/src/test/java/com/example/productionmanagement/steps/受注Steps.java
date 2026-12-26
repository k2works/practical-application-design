package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.顧客の用意;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class 受注Steps {

    private static final int 納品までの日数 = 30;

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private 役割の利用者 利用者;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 同じ依頼の重複とみなされないように、シナリオごとに別の顧客を使う。 */
    private final String 顧客 = "C-" + UUID.randomUUID().toString().substring(0, 12);
    private String 受注番号;

    @前提("「{}」{int} 個の月次依頼を受注として登録している")
    public void 月次依頼を受注として登録している(String 製品名, int 数量) throws IOException, InterruptedException {
        顧客の用意.月次依頼の顧客(jdbcTemplate, 顧客, "卸売企業", "卸売企業の倉庫");
        利用者.替わる("営業");
        String 入力の画面 = "/orders/new?customer=" + 顧客;
        String 納品指定日 = LocalDate.now(ZoneId.of("Asia/Tokyo")).plusDays(納品までの日数).toString();

        HttpResponse<String> 応答 = 画面.送信する(入力の画面, "/orders", Map.of(
                "customer", 顧客,
                "destination", "1",
                "product", 選択肢のコード(画面.開く(入力の画面).body(), 製品名),
                "quantity", String.valueOf(数量),
                "deliveryDate", 納品指定日));

        Matcher 登録 = Pattern.compile("(SO-\\d{6}-\\d{4,}) を登録しました").matcher(応答.body());
        assertThat(登録.find()).as("受注番号が付く").isTrue();
        assertThat(応答.body()).contains(製品名, 数量 + " 個");
        受注番号 = 登録.group(1);
        利用者.替わる("生産管理課");
    }

    /** このシナリオで登録した受注。ほかのステップから使う。 */
    String 登録した受注番号() {
        return 受注番号;
    }

    private static String 選択肢のコード(String 本文, String 名前) {
        Matcher 選択肢 = Pattern.compile("<option value=\"([^\"]+)\"[^>]*>\\S+ " + Pattern.quote(名前) + "</option>")
                .matcher(本文);
        assertThat(選択肢.find()).as(名前 + " を選べる").isTrue();
        return 選択肢.group(1);
    }
}
