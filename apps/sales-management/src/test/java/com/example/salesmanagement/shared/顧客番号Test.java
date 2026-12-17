package com.example.salesmanagement.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** 顧客番号と、顧客マスタの枝番（Bolt 61-1 の表 1）。 */
class 顧客番号Test {

    @Test
    void 枝番は_最終消費者の00() {
        assertThat(new 顧客番号("CST000001").枝番()).isEqualTo("00");
    }

    @Test
    void 空の番号は_業務ルール違反() {
        assertThatThrownBy(() -> new 顧客番号(" ")).isInstanceOf(業務ルール違反.class);
    }
}
