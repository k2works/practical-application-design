package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** 前の期間との比べ方。前期が 0 のときは割合で比べない。 */
class 前期比Test {

    @Test
    void 増えたときは増減と割合が正になる() {
        前期比 比 = new 前期比(108_000, 100_000);

        assertThat(比.増減()).isEqualTo(8_000);
        assertThat(比.割合()).contains(new BigDecimal("8.0"));
    }

    @Test
    void 減ったときは増減が負になる() {
        assertThat(new 前期比(96_500, 100_000).増減()).isEqualTo(-3_500);
    }

    @Test
    void 割合は小数第1位で四捨五入する() {
        assertThat(new 前期比(4, 3).割合()).contains(new BigDecimal("33.3"));
        assertThat(new 前期比(5, 3).割合()).contains(new BigDecimal("66.7"));
    }

    @Test
    void 前期が0のときは比べられない() {
        前期比 比 = new 前期比(5_000, 0);

        assertThat(比.比べられる()).isFalse();
        assertThat(比.割合()).isEmpty();
        assertThat(比.増減()).isEqualTo(5_000);
    }
}
