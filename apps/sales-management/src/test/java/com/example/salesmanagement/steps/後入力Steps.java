package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** 紙の控えの後入力のデモ項目。端末で画面から入力し、記録は DB で確かめる。 */
public class 後入力Steps {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    private 店舗の端末 店舗スタッフ;
    private String 商品コード;
    private String 控え番号;
    private LocalDateTime 販売日時;
    private int 紙の金額;
    private HttpResponse<String> 入力の応答;

    @前提("システムが止まった前日の紙の控えに、番号と販売日時と {int} 円の金額が書かれている")
    public void 紙の控えがある(int 金額) throws IOException, InterruptedException {
        店舗の端末 専務 = new 店舗の端末(port);
        専務.ログインする("senmu", CucumberSpringConfiguration.PASSWORD);
        商品コード = 専務.加工品を登録する("後入力のハム-" + UUID.randomUUID().toString().substring(0, 8), 1980);
        控え番号 = "R-" + UUID.randomUUID().toString().substring(0, 8);
        販売日時 = LocalDateTime.now(時計).minusDays(1).withHour(15).withMinute(30).withSecond(0).withNano(0);
        紙の金額 = 金額;
    }

    @もし("店舗スタッフが、控えの内容を前日の日時で入力する")
    public void 控えを入力する() throws IOException, InterruptedException {
        店舗スタッフ = new 店舗の端末(port);
        店舗スタッフ.ログインする("staff", CucumberSpringConfiguration.PASSWORD);
        入力の応答 = 入力する(UUID.randomUUID().toString());
        assertThat(入力の応答.statusCode()).as("後入力の応答").isEqualTo(302);
    }

    @ならば("販売に「後入力」の印が付く")
    public void 印が付く() {
        assertThat(jdbc.queryForObject(
                "SELECT \"後入力\" FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ?", Boolean.class, 控え番号)).isTrue();
    }

    @かつ("売上は、紙の金額 {int} 円で、前日の販売日に計上される")
    public void 売上が計上される(int 金額) {
        assertThat(jdbc.queryForObject(
                "SELECT CAST(u.\"売上合計\" AS BIGINT) || '@' || CAST(u.\"売上日\" AS VARCHAR)"
                        + " FROM \"売上データ\" u JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                        + " WHERE s.\"外部伝票番号\" = ?", String.class, 控え番号))
                .isEqualTo(金額 + "@" + 販売日時.toLocalDate());
    }

    @かつ("同じ控えの番号を、もう一度入力することはできない")
    public void 二重には入力できない() throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 入力する(UUID.randomUUID().toString());
        assertThat(応答.statusCode()).as("同じ控えをもう一度入力した応答").isEqualTo(422);
        assertThat(応答.body()).contains("この控え番号はすでに入力されています");
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ?", Integer.class, 控え番号)).isEqualTo(1);
    }

    private HttpResponse<String> 入力する(String 確定要求ID) throws IOException, InterruptedException {
        return 店舗スタッフ.後入力する(Map.of(
                "requestId", 確定要求ID,
                "saleDateTime", 販売日時.toString(),
                "receiptNumber", 控え番号,
                "lines[0].productCode", 商品コード,
                "lines[0].quantity", "1",
                "lines[0].paperAmount", String.valueOf(紙の金額)));
    }
}
