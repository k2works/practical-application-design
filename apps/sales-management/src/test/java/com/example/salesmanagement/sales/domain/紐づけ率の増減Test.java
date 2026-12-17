package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** 紐づけ率の前の期間との比べ（Bolt 60-1 の表 1〜8）。増減は、丸めた率（小数第 1 位）の差。 */
class 紐づけ率の増減Test {

    private static final 顧客紐づけの実績 六十二パーセント = new 顧客紐づけの実績(50, 31, 5000, 3100);
    private static final 顧客紐づけの実績 五十五パーセント = new 顧客紐づけの実績(20, 11, 2000, 1100);
    private static final 顧客紐づけの実績 五十パーセント = new 顧客紐づけの実績(20, 10, 2000, 1000);
    private static final 顧客紐づけの実績 販売なし = new 顧客紐づけの実績(0, 0, 0, 0);
    private static final 顧客紐づけの実績 取消だけ = new 顧客紐づけの実績(-1, -1, -864, -864);

    @Test
    void 率が上がったら_正のポイントで出す() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 五十五パーセント);

        assertThat(増減.件数の増減()).contains(new BigDecimal("7.0"));
        assertThat(増減.金額の増減()).contains(new BigDecimal("7.0"));
    }

    @Test
    void 増減は_丸めた率の差で出す() {
        顧客紐づけの実績 三分の二 = new 顧客紐づけの実績(3, 2, 3, 2);
        顧客紐づけの実績 三分の一 = new 顧客紐づけの実績(3, 1, 3, 1);

        紐づけ率の増減 増減 = new 紐づけ率の増減(三分の二, 三分の一);

        // 66.7 - 33.3。丸める前の差（33.33…）ではない
        assertThat(増減.件数の増減()).contains(new BigDecimal("33.4"));
    }

    @Test
    void 件数の率だけが出せるときも_比べられると答える() {
        顧客紐づけの実績 金額の分母なし = new 顧客紐づけの実績(20, 10, 0, 0);

        紐づけ率の増減 増減 = new 紐づけ率の増減(五十パーセント, 金額の分母なし);

        assertThat(増減.件数の増減()).isPresent();
        assertThat(増減.金額の増減()).isEmpty();
        assertThat(増減.比べられるか()).isTrue();
    }

    @Test
    void 率が下がったら_負のポイントで出す() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(五十パーセント, 五十五パーセント);

        assertThat(増減.件数の増減()).contains(new BigDecimal("-5.0"));
        assertThat(増減.金額の増減()).contains(new BigDecimal("-5.0"));
    }

    @Test
    void 率が同じなら_0ポイントで出す_空ではない() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(五十五パーセント, 五十五パーセント);

        assertThat(増減.件数の増減()).contains(new BigDecimal("0.0"));
        assertThat(増減.金額の増減()).contains(new BigDecimal("0.0"));
    }

    @Test
    void 前の期間に販売がなければ_比べない() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 販売なし);

        assertThat(増減.件数の増減()).isEmpty();
        assertThat(増減.金額の増減()).isEmpty();
        assertThat(増減.比べられるか()).isFalse();
    }

    @Test
    void 前の期間が取消だけで分母が0以下なら_比べない() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 取消だけ);

        assertThat(増減.件数の増減()).isEmpty();
        assertThat(増減.金額の増減()).isEmpty();
    }

    @Test
    void 今期の分母が0以下なら_比べない() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(取消だけ, 五十五パーセント);

        assertThat(増減.件数の増減()).isEmpty();
        assertThat(増減.金額の増減()).isEmpty();
        assertThat(増減.比べられるか()).isFalse();
    }

    @Test
    void 件数の率は上がり_金額の率は下がるとき_それぞれ独立に出す() {
        顧客紐づけの実績 今期 = new 顧客紐づけの実績(20, 12, 2000, 800);

        紐づけ率の増減 増減 = new 紐づけ率の増減(今期, 五十五パーセント);

        assertThat(増減.件数の増減()).contains(new BigDecimal("5.0"));
        assertThat(増減.金額の増減()).contains(new BigDecimal("-15.0"));
    }

    @Test
    void 件数か金額のどちらか一方でも出せれば_比べられる() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 五十五パーセント);

        assertThat(増減.比べられるか()).isTrue();
    }

    @Test
    void 比べられないとき_前の期間の率が出せないなら_そう伝える() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 販売なし);

        assertThat(増減.件数の比べられない理由()).contains(比べられない理由.前の期間の率が出せない);
        assertThat(増減.金額の比べられない理由()).contains(比べられない理由.前の期間の率が出せない);
    }

    @Test
    void 比べられないとき_今期の率が出せないなら_そう伝える() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(取消だけ, 五十五パーセント);

        assertThat(増減.件数の比べられない理由()).contains(比べられない理由.今期の率が出せない);
        assertThat(増減.金額の比べられない理由()).contains(比べられない理由.今期の率が出せない);
    }

    @Test
    void どちらの期間でも率が出せないなら_今期を先に伝える() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(販売なし, 販売なし);

        assertThat(増減.件数の比べられない理由()).contains(比べられない理由.今期の率が出せない);
    }

    @Test
    void 比べられるなら_理由はない() {
        紐づけ率の増減 増減 = new 紐づけ率の増減(六十二パーセント, 五十五パーセント);

        assertThat(増減.件数の比べられない理由()).isEmpty();
        assertThat(増減.金額の比べられない理由()).isEmpty();
    }

    @Test
    void 理由は件数と金額で別々に決まる() {
        顧客紐づけの実績 金額の分母なし = new 顧客紐づけの実績(20, 10, 0, 0);

        紐づけ率の増減 増減 = new 紐づけ率の増減(五十パーセント, 金額の分母なし);

        assertThat(増減.件数の比べられない理由()).isEmpty();
        assertThat(増減.金額の比べられない理由()).contains(比べられない理由.前の期間の率が出せない);
    }
}
