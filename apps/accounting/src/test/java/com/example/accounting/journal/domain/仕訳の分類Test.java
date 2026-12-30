package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 訂正できる仕訳の条件（US-11）。 */
class 仕訳の分類Test {

    @ParameterizedTest
    @CsvSource({
            "通常,false,false,",
            "決算整理,false,false,",
            "訂正,false,false,",
            "通常,true,false,この仕訳は訂正済みです。",
            "訂正,false,true,赤伝は訂正できません。",
            "期首残高,false,false,期首残高の仕訳は訂正できません。最初の月を締めるまでは、期首残高の画面で登録し直してください。",
            "期首残高,true,true,期首残高の仕訳は訂正できません。最初の月を締めるまでは、期首残高の画面で登録し直してください。"})
    void 期首残高と赤伝と訂正済は訂正を断る(仕訳区分 区分, boolean 訂正済, boolean 赤伝, String 理由) {
        assertThat(new 仕訳の分類(区分, false, 赤伝).訂正を断る理由(訂正済, false).orElse(null)).isEqualTo(理由);
    }

    @Test
    void 期首残高は_期間を締めた後は訂正できる() {
        assertThat(new 仕訳の分類(仕訳区分.期首残高, false, false).訂正を断る理由(false, true)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"通常,false", "期首残高,true"})
    void 期首残高かは区分で決まる(仕訳区分 区分, boolean 期首残高) {
        assertThat(new 仕訳の分類(区分, false, false).期首残高である()).isEqualTo(期首残高);
    }
    @Test
    void 決算整理を選んで入力した仕訳は_決算の仕訳になる() {
        var 内容 = 仕訳の見本.仕訳(仕訳の見本.借方の行(1, 100), 仕訳の見本.貸方の行(2, 100));

        assertThat(仕訳の分類.入力した仕訳(内容.決算整理にする()))
                .isEqualTo(new 仕訳の分類(仕訳区分.決算整理, true, false));
        assertThat(仕訳の分類.入力した仕訳(内容)).isEqualTo(仕訳の分類.通常の仕訳());
    }

}
