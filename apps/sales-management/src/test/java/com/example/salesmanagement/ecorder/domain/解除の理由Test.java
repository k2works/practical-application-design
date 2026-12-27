package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;

class 解除の理由Test {

    @Test
    void 前後の空白を除いて持つ() {
        assertThat(new 解除の理由("  誤って結んだ  ").値()).isEqualTo("誤って結んだ");
    }

    @Test
    void 空の入力は_理由なしになる() {
        assertThat(解除の理由.入力から(null)).isEmpty();
        assertThat(解除の理由.入力から("  ")).isEmpty();
        assertThat(解除の理由.入力から("誤り")).contains(new 解除の理由("誤り"));
    }

    @Test
    void 空の理由は作れない() {
        assertThatThrownBy(() -> new 解除の理由(" ")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 二百文字までで_二百一文字は作れない() {
        assertThat(new 解除の理由("あ".repeat(200)).値()).hasSize(200);
        String 長すぎる = "あ".repeat(201);

        assertThatThrownBy(() -> new 解除の理由(長すぎる))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("200 文字");
    }
}
