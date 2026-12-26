package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class パスワードの規則Test {

    private final ログインID 利用者 = new ログインID("yamada-taro");

    @Test
    void 仮のパスワードは_16文字の英数字で_毎回違う() {
        Random random = new Random(1);
        String 一つ目 = 初期パスワード.仮に作る(利用者, random).値();

        assertThat(一つ目).matches("[a-zA-Z2-9]{16}").isNotEqualTo(初期パスワード.仮に作る(利用者, random).値());
    }

    @ParameterizedTest
    @ValueSource(strings = {"nagai-ai", "123456789012345678901234567890123456789012345678901234567890123456789012"})
    void 本人のパスワードは_8文字以上で72バイトまで(String 値) {
        assertThat(本人のパスワード.決める(利用者, 値).値()).isEqualTo(値);
    }

    @ParameterizedTest
    @CsvSource({
        "1234abc, 8 文字以上",
        "1234567890123456789012345678901234567890123456789012345678901234567890123, 長すぎます",
        "yamada-taro, 利用者 ID と同じ",
        "password, よく使われる",
        "PassWord123, よく使われる",
        "accounting, よく使われる"
    })
    void 弱いパスワードは断る(String 値, String 理由) {
        assertThatThrownBy(() -> 本人のパスワード.決める(利用者, 値))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining(理由);
    }

    @Test
    void 文字列にしても_値は出ない() {
        assertThat(本人のパスワード.決める(利用者, "correct-horse").toString()).doesNotContain("correct-horse");
    }
}
