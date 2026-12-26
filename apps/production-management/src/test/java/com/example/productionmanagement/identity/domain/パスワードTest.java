package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** パスワードの規則（NFR-S-02、NFR-S-22）。 */
class パスワードTest {

    private final ログインID 管理者 = new ログインID("admin-account");

    @Test
    void 八文字以上なら使える() {
        assertThat(new パスワード(管理者, "correct1").値()).isEqualTo("correct1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abcdefg", "        ", "admin-account", "Admin-Account", "password", "PassWord123"})
    void 短いものとログインIDと同じものと推測されやすいものは使えない(String 値) {
        assertThatThrownBy(() -> new パスワード(管理者, 値)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void ハッシュにできる長さを超えるものは使えない() {
        String 二十五文字で七十五バイト = "あ".repeat(25);

        assertThatThrownBy(() -> new パスワード(管理者, 二十五文字で七十五バイト)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 文字列にしても値は出ない() {
        assertThat(new パスワード(管理者, "correct-horse").toString()).doesNotContain("correct-horse");
    }
}
