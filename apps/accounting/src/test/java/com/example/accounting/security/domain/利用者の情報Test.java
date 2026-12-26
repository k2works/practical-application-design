package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class 利用者の情報Test {

    @ParameterizedTest
    @ValueSource(strings = {"abc", "zeirishi", "taro.yamada_2-b", "a2345678901234567890123456789012345678901234567890"})
    void 利用者IDは_半角の英小文字と数字と記号で3文字から50文字(String loginId) {
        assertThat(利用者の情報.入力から(loginId, "山田", "", 役割.税理士).ログインID().値()).isEqualTo(loginId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ab", "Taro", "山田", "a b", "a/b",
        "a23456789012345678901234567890123456789012345678901"})
    void 形の違う利用者IDは登録できない(String loginId) {
        assertThatThrownBy(() -> 利用者の情報.入力から(loginId, "山田", "", 役割.税理士))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("利用者 ID");
    }

    @Test
    void 氏名は必須で_連絡先は空でもよい() {
        assertThatThrownBy(() -> 利用者の情報.入力から("yamada", " ", "", 役割.税理士))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("氏名");
        assertThat(利用者の情報.入力から("yamada", "山田", " ", 役割.税理士).連絡先()).isEmpty();
        assertThat(利用者の情報.入力から("yamada", "山田", "a@example.com", 役割.税理士).連絡先())
                .contains("a@example.com");
    }
}
