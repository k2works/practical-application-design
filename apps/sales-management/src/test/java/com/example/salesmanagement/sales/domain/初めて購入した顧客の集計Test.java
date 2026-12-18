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
        assertThat(new 初めて購入した顧客の集計(3).人数()).isEqualTo(3);
    }

    @Test
    void 初めての顧客がいなくても_作れる() {
        assertThat(new 初めて購入した顧客の集計(0).人数()).isZero();
    }

    @Test
    void 負の人数は_作れない() {
        assertThatThrownBy(() -> new 初めて購入した顧客の集計(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
