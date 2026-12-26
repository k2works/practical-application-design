package com.example.accounting.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 仕訳の明細の金額は、1 円以上 14 桁まで（データモデル 5.3）。 */
class 仕訳金額Test {

    @ParameterizedTest
    @ValueSource(longs = {1, 99_999_999_999_999L})
    void 境界の金額は使える(long 円) {
        assertThat(new 仕訳金額(金額.円(円)).値()).isEqualTo(金額.円(円));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, 100_000_000_000_000L})
    void 範囲の外は断る(long 円) {
        var 範囲外の金額 = 金額.円(円);
        assertThatThrownBy(() -> new 仕訳金額(範囲外の金額))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("明細の金額は、1 円以上 99,999,999,999,999 円以下で入力してください。");
    }
}
