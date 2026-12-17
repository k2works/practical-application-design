package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** 顧客紐づけ率の境界値（Bolt 58-1 の表 1〜6）。 */
class 顧客紐づけの実績Test {

    @Test
    void 販売が1件もない期間は_率がない() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(0, 0, 0, 0);

        assertThat(実績.件数の率()).isEmpty();
        assertThat(実績.金額の率()).isEmpty();
    }

    @Test
    void すべて匿名なら_率は0パーセント() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(2, 0, 1728, 0);

        assertThat(実績.件数の率()).contains(new BigDecimal("0.0"));
        assertThat(実績.金額の率()).contains(new BigDecimal("0.0"));
    }

    @Test
    void すべて顧客ありなら_率は100パーセント() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(3, 3, 2592, 2592);

        assertThat(実績.件数の率()).contains(new BigDecimal("100.0"));
        assertThat(実績.金額の率()).contains(new BigDecimal("100.0"));
    }

    @Test
    void 顧客ありと匿名が半々なら_件数も金額も50パーセント() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(2, 1, 1728, 864);

        assertThat(実績.件数の率()).contains(new BigDecimal("50.0"));
        assertThat(実績.金額の率()).contains(new BigDecimal("50.0"));
    }

    @Test
    void 率は小数第1位で四捨五入する() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(3, 1, 2592, 864);

        assertThat(実績.件数の率()).contains(new BigDecimal("33.3"));
        assertThat(実績.金額の率()).contains(new BigDecimal("33.3"));
    }

    @Test
    void 紐づかない分は_全体から紐づけた分を引いた値() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(5, 2, 4320, 1728);

        assertThat(実績.未紐づけの件数()).isEqualTo(3);
        assertThat(実績.未紐づけの金額()).isEqualTo(2592);
    }

    @Test
    void 取消だけの期間で分母が負のときは_率がない() {
        顧客紐づけの実績 実績 = new 顧客紐づけの実績(-1, -1, -864, -864);

        assertThat(実績.件数の率()).isEmpty();
        assertThat(実績.金額の率()).isEmpty();
    }
}
