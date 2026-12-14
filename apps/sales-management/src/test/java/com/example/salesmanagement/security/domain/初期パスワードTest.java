package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class 初期パスワードTest {

    private final ログインID 専務 = new ログインID("senmu-account");

    @Test
    void 八文字以上なら使える() {
        assertThat(new 初期パスワード(専務, "a".repeat(8)).値()).hasSize(8);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abcdefg", "senmu-account", "        "})
    void 短いものとログインIDと同じものと空白だけは使えない(String 値) {
        assertThatThrownBy(() -> new 初期パスワード(専務, 値)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ハッシュにできる長さを超えるものは使えない() {
        String 長すぎる値 = "a".repeat(73);

        assertThatThrownBy(() -> new 初期パスワード(専務, 長すぎる値)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 文字列にしても値は出ない() {
        assertThat(new 初期パスワード(専務, "correct-horse").toString()).doesNotContain("correct-horse");
    }
}
