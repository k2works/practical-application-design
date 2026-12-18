package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Bolt 72-1 の境界値の表 1〜3。 */
class 表の顧客の内訳Test {

    @Test
    @DisplayName("どちらも 0 人の内訳は作れる")
    void どちらも0人() {
        assertThat(new 表の顧客の内訳(0, 0).二回以上()).isZero();
    }

    @Test
    @DisplayName("2 回以上が負の内訳は作れない")
    void 二回以上が負() {
        assertThatThrownBy(() -> new 表の顧客の内訳(-1, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("初めてが負の内訳は作れない")
    void 初めてが負() {
        assertThatThrownBy(() -> new 表の顧客の内訳(0, -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
