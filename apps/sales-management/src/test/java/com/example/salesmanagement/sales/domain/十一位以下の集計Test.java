package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * 上位に入らなかった顧客の集計（US-21）。顧客は、取り消したあとの購入金額が 0 円より大きい人だけなので、
 * 人数が 1 人以上なら合計金額は 1 円以上、人数が 0 人なら合計金額も購入回数も 0（IT14 L3）。
 * 平均金額は、合計金額を人数で割り、小数点以下を四捨五入する（IT15 Q41）。
 */
class 十一位以下の集計Test {

    @Test
    void 顧客がいなければ_行を出さない() {
        assertThat(new 十一位以下の集計(0, 0, 0).あるか()).isFalse();
    }

    @Test
    void 顧客がいれば_行を出す() {
        assertThat(new 十一位以下の集計(2, 1728, 2).あるか()).isTrue();
    }

    @ParameterizedTest(name = "人数 {0}・合計金額 {1}・購入回数 {2} は作れない")
    @CsvSource({"-1, 0, 0", "-1, 864, 1", "0, 1, 0", "0, -1, 0", "0, 0, 1", "1, 0, 1", "2, -864, 2"})
    void 人数と合計金額と購入回数が食い違う値は_作れない(long 人数, long 合計金額, long 購入回数) {
        assertThatThrownBy(() -> new 十一位以下の集計(人数, 合計金額, 購入回数))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 購入回数は_期間の前の販売を取り消すと負になりうるので_負でも作れる() {
        assertThat(new 十一位以下の集計(1, 1272, -1).購入回数()).isEqualTo(-1);
    }

    @ParameterizedTest(name = "{0} 人・合計 {1} 円の平均は {2} 円")
    @CsvSource({"0, 0, 0", "2, 1728, 864", "2, 1001, 501", "3, 1000, 333", "3, 2000, 667"})
    void 平均金額は_合計金額を人数で割り_四捨五入する(long 人数, long 合計金額, long 期待) {
        assertThat(new 十一位以下の集計(人数, 合計金額, 人数).平均金額()).isEqualTo(期待);
    }
}
