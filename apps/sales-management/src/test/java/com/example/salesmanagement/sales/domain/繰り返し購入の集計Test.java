package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * 期間に 2 回以上購入した顧客の人数と、紐づけ済みの顧客に対する割合（US-21、IT16 Q46）。
 * 人数は、紐づけ済みの人数を超えない。割合は、紐づけ率と同じ丸め（小数第 1 位で四捨五入）。
 */
class 繰り返し購入の集計Test {

    @Test
    void 紐づけ済みの人数が0なら_行を出さない() {
        assertThat(new 繰り返し購入の集計(0, 0).割合()).isEmpty();
    }

    @Test
    void 紐づけ済みの顧客がいれば_人数が0でも行を出す() {
        assertThat(new 繰り返し購入の集計(0, 12).割合()).isPresent();
    }

    @ParameterizedTest(name = "2 回以上 {0} 人・紐づけ済み {1} 人の割合は {2}%")
    @CsvSource({"3, 12, 25.0", "0, 12, 0.0", "12, 12, 100.0", "3, 7, 42.9", "1, 3, 33.3", "2, 3, 66.7"})
    void 割合は_紐づけ済みの人数に対して_小数第1位で四捨五入する(long 人数, long 紐づけ済み, String 期待) {
        assertThat(new 繰り返し購入の集計(人数, 紐づけ済み).割合()).contains(new BigDecimal(期待));
    }

    @Test
    void 紐づけ済みの人数が0なら_割合は出さない() {
        assertThat(new 繰り返し購入の集計(0, 0).割合()).isEmpty();
    }

    @ParameterizedTest(name = "2 回以上 {0} 人・紐づけ済み {1} 人は作れない")
    @CsvSource({"-1, 12", "13, 12", "1, 0", "1, -1"})
    void 人数が紐づけ済みの人数を超える値や負の値は_作れない(long 人数, long 紐づけ済み) {
        assertThatThrownBy(() -> new 繰り返し購入の集計(人数, 紐づけ済み)).isInstanceOf(IllegalArgumentException.class);
    }
}
