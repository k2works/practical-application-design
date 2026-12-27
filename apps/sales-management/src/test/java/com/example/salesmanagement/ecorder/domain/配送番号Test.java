package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;

/** 配送業者が付けた配送番号。 */
class 配送番号Test {

    @Test
    void 前後の空白は除く() {
        assertThat(new 配送番号("  1234-5678 ").値()).isEqualTo("1234-5678");
    }

    @Test
    void 空は_断る() {
        assertThatThrownBy(() -> new 配送番号("  ")).isInstanceOf(業務ルール違反.class).hasMessageContaining("配送番号を入力");
        assertThatThrownBy(() -> new 配送番号(null)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 三十文字までは良く_超えると断る() {
        assertThat(new 配送番号("1".repeat(30)).値()).hasSize(30);
        String 長すぎる = "1".repeat(31);

        assertThatThrownBy(() -> new 配送番号(長すぎる)).isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("30 文字以内");
    }
}
