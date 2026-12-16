package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.sales.domain.前期比;
import org.junit.jupiter.api.Test;

/** 前期比の画面の文字。前期が 0 のときは割合で比べない。 */
class 前期比の表示Test {

    @Test
    void 増えたときは_プラスを付ける() {
        assertThat(前期比の表示.増減(new 前期比(108_000, 100_000))).isEqualTo("+8.0%");
    }

    @Test
    void 減ったときは_マイナスを付ける() {
        assertThat(前期比の表示.増減(new 前期比(96_500, 100_000))).isEqualTo("-3.5%");
    }

    @Test
    void 変わらないときは符号を付けない() {
        assertThat(前期比の表示.増減(new 前期比(100, 100))).isEqualTo("0.0%");
    }

    @Test
    void 割合は小数第1位で四捨五入する() {
        // 1 / 3 = 33.333...、2 / 3 = 66.666...
        assertThat(前期比の表示.増減(new 前期比(4, 3))).isEqualTo("+33.3%");
        assertThat(前期比の表示.増減(new 前期比(5, 3))).isEqualTo("+66.7%");
    }

    @Test
    void 比率は今期が前期の何パーセントかで見せる() {
        assertThat(前期比の表示.比率(new 前期比(105_000, 100_000))).isEqualTo("105%");
        assertThat(前期比の表示.比率(new 前期比(96_500, 100_000))).isEqualTo("96.5%");
        assertThat(前期比の表示.比率(new 前期比(100, 100))).isEqualTo("100%");
        assertThat(前期比の表示.比率(new 前期比(4, 3))).isEqualTo("133.3%");
        assertThat(前期比の表示.比率(new 前期比(0, 100))).isEqualTo("0%");
    }

    @Test
    void 前期が0のときは前期なしと出す() {
        前期比 比 = new 前期比(5_000, 0);

        assertThat(前期比の表示.比率(比)).isEqualTo("前期なし");
        assertThat(前期比の表示.増減(比)).isEqualTo("前期なし");
    }
}
