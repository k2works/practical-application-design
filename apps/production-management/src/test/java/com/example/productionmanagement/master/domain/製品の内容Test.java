package com.example.productionmanagement.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 製品として登録できる内容（US-01）。 */
class 製品の内容Test {

    @Test
    void 前後の空白を除いて持つ() {
        assertThat(new 製品名("\u3000ブラケット A ").値()).isEqualTo("ブラケット A");
        assertThat(new 材質(" アルミ\u3000").値()).isEqualTo("アルミ");
        assertThat(new 価格帯(" 中 ").値()).isEqualTo("中");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\u3000"})
    void 製品名と材質は空にできない(String 値) {
        assertThatThrownBy(() -> new 製品名(値)).isInstanceOf(業務ルール違反.class).hasMessage("製品名を入力してください");
        assertThatThrownBy(() -> new 材質(値)).isInstanceOf(業務ルール違反.class).hasMessage("材質を入力してください");
    }

    @Test
    void 価格帯は空にできる() {
        assertThat(new 価格帯("").値()).isEmpty();
    }

    @Test
    void 製品名は百文字_材質と価格帯は五十文字まで使える() {
        assertThat(new 製品名("あ".repeat(100)).値()).hasSize(100);
        assertThat(new 材質("あ".repeat(50)).値()).hasSize(50);
        assertThat(new 価格帯("あ".repeat(50)).値()).hasSize(50);

        String 百一文字 = "あ".repeat(101);
        String 五十一文字 = "あ".repeat(51);
        assertThatThrownBy(() -> new 製品名(百一文字)).hasMessage("製品名は 100 文字以内で入力してください");
        assertThatThrownBy(() -> new 材質(五十一文字)).hasMessage("材質は 50 文字以内で入力してください");
        assertThatThrownBy(() -> new 価格帯(五十一文字)).hasMessage("価格帯は 50 文字以内で入力してください");
    }

    @ParameterizedTest
    @ValueSource(strings = {"A\nB", "A\u0000B"})
    void 改行などの制御文字は使えない(String 値) {
        assertThatThrownBy(() -> new 製品名(値)).isInstanceOf(業務ルール違反.class)
                .hasMessage("製品名に、改行などの制御文字は使えません");
    }

    @ParameterizedTest
    @EnumSource(製品区分.class)
    void 製品区分は名前で選べる(製品区分 区分) {
        assertThat(製品区分.選ぶ(区分.name())).isEqualTo(区分);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "樹脂加工製品"})
    void 一覧にない製品区分は選べない(String 値) {
        assertThatThrownBy(() -> 製品区分.選ぶ(値)).isInstanceOf(業務ルール違反.class).hasMessage("製品区分を選んでください");
    }
}
