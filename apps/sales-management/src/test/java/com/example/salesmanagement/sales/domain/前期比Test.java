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
        assertThat(比.表示()).isEqualTo("+8.0%");
    }

    @Test
    void 減ったときは負になる() {
        前期比 比 = new 前期比(96_500, 100_000);

        assertThat(比.増減()).isEqualTo(-3_500);
        assertThat(比.表示()).isEqualTo("-3.5%");
    }

    @Test
    void 変わらないときは符号を付けない() {
        assertThat(new 前期比(100, 100).表示()).isEqualTo("0.0%");
    }

    @Test
    void 割合は小数第1位で四捨五入する() {
        // 1 / 3 = 33.333...
        assertThat(new 前期比(4, 3).表示()).isEqualTo("+33.3%");
        // 2 / 3 = 66.666...
        assertThat(new 前期比(5, 3).表示()).isEqualTo("+66.7%");
    }

    @Test
    void 比率は今期が前期の何パーセントかで見せる() {
        assertThat(new 前期比(105_000, 100_000).比率の表示()).isEqualTo("105%");
        assertThat(new 前期比(96_500, 100_000).比率の表示()).isEqualTo("96.5%");
        assertThat(new 前期比(100, 100).比率の表示()).isEqualTo("100%");
        assertThat(new 前期比(4, 3).比率の表示()).isEqualTo("133.3%");
        assertThat(new 前期比(0, 100).比率の表示()).isEqualTo("0%");
    }

    @Test
    void 前期が0のときは比率を出さない() {
        assertThat(new 前期比(5_000, 0).比率の表示()).isEqualTo("前期なし");
    }

    @Test
    void 前期が0のときは比べられない() {
        前期比 比 = new 前期比(5_000, 0);

        assertThat(比.比べられる()).isFalse();
        assertThat(比.割合()).isEmpty();
        assertThat(比.表示()).isEqualTo("前期なし");
        assertThat(比.増減()).isEqualTo(5_000);
    }
}
