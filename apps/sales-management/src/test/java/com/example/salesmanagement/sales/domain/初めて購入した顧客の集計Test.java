package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * 期間に初めて購入した顧客の人数（US-21、IT16 Q47）。期間の中に購入があり、期間より前に購入がない顧客。
 */
class 初めて購入した顧客の集計Test {

    @Test
    void 人数を答える() {
        assertThat(new 初めて購入した顧客の集計(3, 12).人数()).isEqualTo(3);
    }

    @Test
    void 初めての顧客がいなくても_作れる() {
        assertThat(new 初めて購入した顧客の集計(0, 0).人数()).isZero();
    }

    @Test
    void 負の人数は_作れない() {
        assertThatThrownBy(() -> new 初めて購入した顧客の集計(-1, 12)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 紐づけ済みの全員が初めてでも_作れる() {
        assertThat(new 初めて購入した顧客の集計(12, 12).あるか()).isTrue();
    }

    @Test
    void 紐づけ済みの人数を超える初めての人数は_作れない() {
        assertThatThrownBy(() -> new 初めて購入した顧客の集計(13, 12)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 紐づけ済みが0人なら_行を出さない() {
        assertThat(new 初めて購入した顧客の集計(0, 0).あるか()).isFalse();
    }
}
