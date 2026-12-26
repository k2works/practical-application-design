package com.example.accounting.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.testsupport.性質;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 金額は円単位の整数で、円未満を持たない（ドメインモデル設計 6.1）。 */
class 金額Test {

    @ParameterizedTest
    @ValueSource(strings = {"0.5", "100.01", "-0.1"})
    void 円未満は丸めずに断る(String 値) {
        var 円未満の値 = new BigDecimal(値);
        assertThatThrownBy(() -> new 金額(円未満の値))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("金額は円単位の整数で入力してください。");
    }

    @Test
    void 書き方が違っても同じ金額は等しい() {
        assertThat(new 金額(new BigDecimal("100.00"))).isEqualTo(金額.円(100)).hasSameHashCodeAs(金額.円(100));
        assertThat(new 金額(new BigDecimal("1E+2"))).isEqualTo(金額.円(100));
    }

    @Test
    void 足し引きと合計() {
        assertThat(金額.円(100).足す(金額.円(30))).isEqualTo(金額.円(130));
        assertThat(金額.円(100).引く(金額.円(130))).isEqualTo(金額.円(-30));
        assertThat(金額.合計(Stream.of(金額.円(1), 金額.円(2), 金額.円(3)))).isEqualTo(金額.円(6));
        assertThat(金額.合計(Stream.empty())).isEqualTo(金額.円(0));
    }

    @Test
    void ゼロと負を見分ける() {
        assertThat(金額.円(0).ゼロである()).isTrue();
        assertThat(金額.円(1).ゼロである()).isFalse();
        assertThat(金額.円(-1).負である()).isTrue();
        assertThat(金額.円(0).負である()).isFalse();
    }

    @Test
    void 桁区切りで表す() {
        assertThat(金額.円(1_234_567).表示()).isEqualTo("1,234,567 円");
        assertThat(金額.円(-1_000).表示()).isEqualTo("-1,000 円");
    }

    @Test
    void 足して引くと元に戻る() {
        性質.いつも成り立つ(乱数 -> {
            金額 元 = 金額.円(乱数.nextLong(-99_999_999_999_999L, 100_000_000_000_000L));
            金額 相手 = 金額.円(乱数.nextLong(-99_999_999_999_999L, 100_000_000_000_000L));

            assertThat(元.足す(相手).引く(相手)).isEqualTo(元);
            assertThat(元.引く(相手)).isEqualTo(元.足す(相手.符号を反転する()));
        });
    }
}
