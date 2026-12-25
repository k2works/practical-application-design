package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ログインIDTest {

    @Test
    void 英小文字と数字と記号を使える() {
        assertThat(new ログインID("press-01.kyoyo_a").値()).isEqualTo("press-01.kyoyo_a");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "Sato", "さとう", "sato taro", "sato@example.com"})
    void それ以外の文字は使えない(String 値) {
        assertThatThrownBy(() -> new ログインID(値)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 五十文字まで使える() {
        assertThat(new ログインID("a".repeat(50)).値()).hasSize(50);

        String 長すぎる値 = "a".repeat(51);
        assertThatThrownBy(() -> new ログインID(長すぎる値)).isInstanceOf(IllegalArgumentException.class);
    }
}
