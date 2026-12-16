package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** 提案の記録のデモ項目。端末で画面から記録し、顧客の詳細で履歴を確かめる。 */
public class 提案Steps {

    private static final String 取引先コード = "CTP001";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    private 店舗の端末 店舗スタッフ;
    private String 商品コード;
    private String 商品名;
    private String 販売番号;
    private String 提案番号;

    @前提("店舗スタッフが顧客「{word}」に商品を販売している")
    public void 顧客に販売している(String 氏名) throws IOException, InterruptedException {
        店舗の端末 専務 = new 店舗の端末(port);
        専務.ログインする("senmu", CucumberSpringConfiguration.PASSWORD);
        商品名 = "提案のハム-" + UUID.randomUUID().toString().substring(0, 8);
        商品コード = 専務.加工品を登録する(商品名, 1980);
        顧客を用意する(氏名);
        店舗スタッフ = new 店舗の端末(port);
        店舗スタッフ.ログインする("staff", CucumberSpringConfiguration.PASSWORD);
        販売番号 = 店舗スタッフ.顧客に販売を確定する(UUID.randomUUID().toString(), 商品コード, 1, 取引先コード)
                .path("saleNumber").asString();
    }

    @もし("店舗スタッフが、その販売を引き継いで提案を記録する")
    public void 販売を引き継いで開く() throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 店舗スタッフ.画面を開く("/proposals?customer=" + 顧客番号() + "&sale=" + 販売番号);
        assertThat(応答.statusCode()).isEqualTo(200);
        assertThat(応答.body()).contains("今日の販売：" + 販売番号);
    }

    @かつ("調理法「{word}」と反応「{word}」を選ぶ")
    public void 選んで記録する(String 調理法, String 反応) throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 店舗スタッフ.フォームを送る(
                "/proposals?customer=" + 顧客番号() + "&sale=" + 販売番号, "/proposals", Map.of(
                        "requestId", UUID.randomUUID().toString(),
                        "customer", 顧客番号(),
                        "sale", 販売番号,
                        "productCodes", 商品コード,
                        "cookingMethod", 調理法,
                        "reaction", 反応));
        assertThat(応答.statusCode()).as("提案の記録の応答").isEqualTo(302);
        String 遷移先 = 応答.headers().firstValue("Location").orElse("");
        assertThat(遷移先).contains("done=PR");
        提案番号 = 遷移先.substring(遷移先.indexOf("done=") + "done=".length());
    }

    @ならば("顧客の詳細の提案履歴に、提案した商品と反応が出る")
    public void 詳細に出る() throws IOException, InterruptedException {
        assertThat(顧客の詳細()).contains(商品名, "焼く", "喜んだ");
        assertThat(jdbc.queryForObject(
                "SELECT \"店頭販売番号\" FROM \"提案履歴データ\" WHERE \"提案番号\" = ?", String.class, 提案番号))
                .isEqualTo(販売番号);
    }

    @かつ("後から反応を「{word}」に追記すると、履歴は {int} 件になり、現在の反応は「{word}」になる")
    public void 反応を追記する(String 反応, int 件数, String 現在) throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 店舗スタッフ.フォームを送る(
                "/proposals?customer=" + 顧客番号(), "/proposals/" + 提案番号 + "/reactions",
                Map.of("customer", 顧客番号(), "reaction", 反応, "requestId", UUID.randomUUID().toString()));
        assertThat(応答.statusCode()).as("反応の追記の応答").isEqualTo(302);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"提案反応データ\" r JOIN \"提案履歴データ\" h ON h.\"ID\" = r.\"提案ID\""
                        + " WHERE h.\"提案番号\" = ?", Integer.class, 提案番号)).isEqualTo(件数);
        assertThat(顧客の詳細()).contains(現在).doesNotContain("喜んだ");
    }

    private String 顧客の詳細() throws IOException, InterruptedException {
        return 店舗スタッフ.画面を開く("/customers/" + 顧客番号()).body();
    }

    private String 顧客番号() {
        return 取引先コード;
    }

    private void 顧客を用意する(String 氏名) {
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\","
                + " \"作成者\", \"更新者\") VALUES (?, ?, CAST('顧客' AS \"取引先区分\"), 'test', 'test')",
                取引先コード, 氏名);
        jdbc.update("INSERT INTO \"顧客マスタ\" (\"取引先コード\", \"顧客枝番\", \"顧客区分\", \"顧客名\","
                + " \"会員番号\", \"作成者\", \"更新者\")"
                + " VALUES (?, '00', CAST('最終消費者' AS \"顧客区分\"), ?, ?, 'test', 'test')",
                取引先コード, 氏名, "M-P0001");
    }
}
