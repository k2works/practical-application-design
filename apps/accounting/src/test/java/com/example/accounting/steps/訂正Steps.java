package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.testsupport.記録の初期化;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT4 のデモ項目。業務の判断は書かず、端末を操作して結果を確かめる。 */
public class 訂正Steps {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private 経理の端末 端末;
    private int 元の仕訳;

    @Before("@demo-IT4")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        端末 = new 経理の端末(port);
    }

    @After("@demo-IT4")
    public void 端末を片付ける() {
        端末.close();
        // 訂正の関係は仕訳を指すので、ほかのシナリオが仕訳を消せるように、ここで戻す。
        記録の初期化.戻す(jdbcTemplate);
    }

    @前提("確定した売上の仕訳がある")
    public void 確定した売上の仕訳がある() {
        try (経理の端末 責任者の端末 = new 経理の端末(port)) {
            責任者の端末.ログインする("sekinin", CucumberSpringConfiguration.責任者のパスワード);
            責任者の端末.会計年度を作る(LocalDate.of(2027, 4, 1));
        }
        端末.ログインする("keiri", CucumberSpringConfiguration.PASSWORD);
        Stream.of("売掛金", "売上高", "仮受消費税").map(見本の科目::名前で選ぶ).forEach(端末::勘定科目を登録する);
        元の仕訳 = 端末.下書きを送る(UUID.randomUUID().toString(), new 仕訳の入力(LocalDate.of(2027, 4, 10), List.of(
                new 仕訳の入力.行("借方", 見本の科目.名前で選ぶ("売掛金"), 110_000),
                new 仕訳の入力.行("貸方", 見本の科目.名前で選ぶ("売上高"), 100_000),
                new 仕訳の入力.行("貸方", 見本の科目.名前で選ぶ("仮受消費税"), 10_000))));
        端末.確定を送る(元の仕訳, UUID.randomUUID().toString());
    }

    @もし("理由を入れて、金額を直して訂正を確定する")
    public void 金額を直して訂正を確定する() {
        端末.金額を直して訂正する(元の仕訳, LocalDate.of(2027, 4, 20), "金額の入力誤り", List.of(121_000, 110_000, 11_000));
    }

    @ならば("元の仕訳は訂正済で残り、赤伝と黒伝ができ、試算表は直した金額になる")
    public void 訂正の結果を確かめる() {
        assertThat(端末.詳細の本文(元の仕訳))
                .contains("J-2027-000001", "110,000", "訂正の経緯", "J-2027-000002", "J-2027-000003", "金額の入力誤り")
                .doesNotContain("訂正する");
        assertThat(端末.試算表の行(YearMonth.of(2027, 4), "11410")).contains("121,000");
        assertThat(端末.試算表の行(YearMonth.of(2027, 4), "41110")).contains("110,000");
    }
}
