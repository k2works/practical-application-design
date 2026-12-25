package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 取引要素区分が、財務諸表の種類と貸借の側と費用区分の要否を答える（ドメインモデル設計 7.1）。 */
class 取引要素区分Test {

    @ParameterizedTest
    @CsvSource({
        "資産, BS, 借方, false",
        "負債, BS, 貸方, false",
        "純資産, BS, 貸方, false",
        "収益, PL, 貸方, false",
        "費用, PL, 借方, true"
    })
    void 区分から決まる(取引要素区分 区分, BSPL区分 bspl, 貸借区分 貸借, boolean 費用区分が必須) {
        assertThat(区分.bspl区分()).isEqualTo(bspl);
        assertThat(区分.貸借区分()).isEqualTo(貸借);
        assertThat(区分.費用区分が必須か()).isEqualTo(費用区分が必須);
    }
}
