package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 紐づけ率の前の期間との比べ（Bolt 60-1 の表 1〜8、Bolt 66-1 の 3×3）。差は、丸めた率（小数第 1 位）の差。
 * 結果は、比べられた（差）か、比べられない（理由）の、どちらか 1 つ。
 */
class 紐づけ率の増減Test {

    private static final 顧客紐づけの実績 六十二パーセント = new 顧客紐づけの実績(50, 31, 5000, 3100);
    private static final 顧客紐づけの実績 五十五パーセント = new 顧客紐づけの実績(20, 11, 2000, 1100);
    private static final 顧客紐づけの実績 五十パーセント = new 顧客紐づけの実績(20, 10, 2000, 1000);
    private static final 顧客紐づけの実績 販売なし = new 顧客紐づけの実績(0, 0, 0, 0);
    private static final 顧客紐づけの実績 取消だけ = new 顧客紐づけの実績(-1, -1, -864, -864);

    @Test
    void 率が上がったら_正のポイントで出す() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 五十五パーセント);

        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("7.0")));
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("7.0")));
    }

    @Test
    void 差は_丸めた率の差で出す() {
        顧客紐づけの実績 三分の二 = new 顧客紐づけの実績(3, 2, 3, 2);
        顧客紐づけの実績 三分の一 = new 顧客紐づけの実績(3, 1, 3, 1);

        紐づけ率の増減 増減 = new 紐づけ率の増減(三分の二, 三分の一);

        // 66.7 - 33.3。丸める前の差（33.33…）ではない
        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("33.4")));
    }

    @Test
    void 率が下がったら_負のポイントで出す() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(五十パーセント, 五十五パーセント);

        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("-5.0")));
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("-5.0")));
    }

    @Test
    void 率が同じなら_0ポイントで出す_比べられないではない() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(五十五パーセント, 五十五パーセント);

        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("0.0")));
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("0.0")));
    }

    @Test
    void 件数の率は上がり_金額の率は下がるとき_それぞれ独立に出す() {
        顧客紐づけの実績 今期 = new 顧客紐づけの実績(20, 12, 2000, 800);

        紐づけ率の増減 増減 = new 紐づけ率の増減(今期, 五十五パーセント);

        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("5.0")));
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("-15.0")));
    }

    @ParameterizedTest(name = "今期と前の期間の率の出方（{index}）：比べられないときの理由は {2}")
    @MethodSource("比べられない組み合わせ")
    void 率が出せない期間があれば_比べられない_今期を先に伝える(
            顧客紐づけの実績 今期, 顧客紐づけの実績 前期, 比べられない理由 理由) {
        紐づけ率の増減 増減 = new 紐づけ率の増減(今期, 前期);

        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられない(理由));
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられない(理由));
        assertThat(増減.比べられるか()).isFalse();
    }

    /** 3×3 のうち、比べられる 1 通り（今期・前の期間とも率が出る）を除く 8 通り。 */
    static Stream<Arguments> 比べられない組み合わせ() {
        return Stream.of(
                Arguments.of(六十二パーセント, 販売なし, 比べられない理由.前の期間の率が出せない),
                Arguments.of(六十二パーセント, 取消だけ, 比べられない理由.前の期間の率が出せない),
                Arguments.of(販売なし, 五十五パーセント, 比べられない理由.今期の率が出せない),
                Arguments.of(販売なし, 販売なし, 比べられない理由.今期の率が出せない),
                Arguments.of(販売なし, 取消だけ, 比べられない理由.今期の率が出せない),
                Arguments.of(取消だけ, 五十五パーセント, 比べられない理由.今期の率が出せない),
                Arguments.of(取消だけ, 販売なし, 比べられない理由.今期の率が出せない),
                Arguments.of(取消だけ, 取消だけ, 比べられない理由.今期の率が出せない));
    }

    @Test
    void 件数か金額のどちらか一方でも出せれば_比べられる() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 五十五パーセント);

        assertThat(増減.比べられるか()).isTrue();
    }

    @Test
    void 金額の率だけが出せるときも_比べられると答える() {
        顧客紐づけの実績 件数の分母なし = new 顧客紐づけの実績(0, 0, 2000, 1000);

        紐づけ率の増減 増減 = new 紐づけ率の増減(件数の分母なし, 五十五パーセント);

        assertThat(増減.件数の比べた結果()).isEqualTo(new 比べた結果.比べられない(比べられない理由.今期の率が出せない));
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("-5.0")));
        assertThat(増減.比べられるか()).isTrue();
    }

    @Test
    void 件数の率だけが出せるときも_比べられると答える_結果は件数と金額で別々に決まる() {
        顧客紐づけの実績 金額の分母なし = new 顧客紐づけの実績(20, 10, 0, 0);

        紐づけ率の増減 増減 = new 紐づけ率の増減(五十パーセント, 金額の分母なし);

        assertThat(増減.件数の比べた結果()).isInstanceOf(比べた結果.比べられた.class);
        assertThat(増減.金額の比べた結果()).isEqualTo(new 比べた結果.比べられない(比べられない理由.前の期間の率が出せない));
        assertThat(増減.比べられるか()).isTrue();
    }
}
