package com.example.salesmanagement.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class 金額Test {

    @Test
    void 足せる() {
        assertThat(new 金額(100).足す(new 金額(23))).isEqualTo(new 金額(123));
    }

    @Test
    void 個数を掛ける() {
        assertThat(new 金額(1200).掛ける(2)).isEqualTo(new 金額(2400));
    }

    @ParameterizedTest
    @CsvSource({"切り捨て, 9", "切り上げ, 10", "四捨五入, 10"})
    void 税率を掛けた端数は丸め方に従う(円未満の丸め方 丸め方, long 期待) {
        // 119 円の 8% は 9.52 円
        assertThat(new 金額(119).割合分(new BigDecimal("0.080"), 丸め方)).isEqualTo(new 金額(期待));
    }
}
