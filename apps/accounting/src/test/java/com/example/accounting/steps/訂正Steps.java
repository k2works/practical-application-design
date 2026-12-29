package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/** IT4 のデモ項目。業務の判断は書かず、端末を操作して結果を確かめる。 */
public class 訂正Steps {

    private final IT4の端末 端末の用意;

    private int 元の仕訳;

    private 経理の端末.帳簿の追跡 たどった先;

    public 訂正Steps(IT4の端末 端末の用意) {
        this.端末の用意 = 端末の用意;
    }

    @前提("確定した売上の仕訳がある")
    public void 確定した売上の仕訳がある() {
        端末の用意.会計年度と科目を用意する(Stream.of("売掛金", "売上高", "仮受消費税"));
        元の仕訳 = 端末の用意.端末().下書きを送る(UUID.randomUUID().toString(), new 仕訳の入力(LocalDate.of(2027, 4, 10), List.of(
                new 仕訳の入力.行("借方", 見本の科目.名前で選ぶ("売掛金"), 110_000),
                new 仕訳の入力.行("貸方", 見本の科目.名前で選ぶ("売上高"), 100_000),
                new 仕訳の入力.行("貸方", 見本の科目.名前で選ぶ("仮受消費税"), 10_000))));
        端末の用意.端末().確定を送る(元の仕訳, UUID.randomUUID().toString());
    }

    @もし("理由を入れて、金額を直して訂正を確定する")
    public void 金額を直して訂正を確定する() {
        端末の用意.端末().金額を直して訂正する(元の仕訳, LocalDate.of(2027, 4, 20), "金額の入力誤り", List.of(121_000, 110_000, 11_000));
    }

    @ならば("元の仕訳は訂正済で残り、赤伝と黒伝ができ、試算表は直した金額になる")
    public void 訂正の結果を確かめる() {
        assertThat(端末の用意.端末().詳細の本文(元の仕訳))
                .contains("J-2027-000001", "110,000", "訂正の経緯", "J-2027-000002", "J-2027-000003", "金額の入力誤り")
                .doesNotContain("訂正する");
        assertThat(端末の用意.端末().試算表の行(YearMonth.of(2027, 4), "11410")).contains("121,000");
        assertThat(端末の用意.端末().試算表の行(YearMonth.of(2027, 4), "41110")).contains("110,000");
    }

    @もし("試算表の売掛金から総勘定元帳を開き、明細の 1 行を選ぶ")
    public void 試算表から元帳と仕訳へたどる() {
        確定した売上の仕訳がある();
        たどった先 = 端末の用意.端末().試算表から元帳と仕訳へたどる(YearMonth.of(2027, 4), "11410", "売掛金");
    }

    @ならば("元帳の終了残高は試算表と一致し、仕訳の詳細が表示される")
    public void たどった結果を確かめる() {
        assertThat(たどった先.元帳の行()).contains("110,000");
        assertThat(たどった先.試算表の行()).contains("110,000");
        assertThat(たどった先.詳細の本文()).contains("仕訳の詳細", "J-2027-000001");
    }
}
