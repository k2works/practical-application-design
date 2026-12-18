package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.顧客番号;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * 紐づけ済み全体の合計（US-21、IT15 Q42）。表に出る顧客（上位と 11 位以下）の人数・金額・購入回数の合計。
 * 取り消して 0 円以下になった顧客は、どちらにも入らないので、合計にも入らない。
 */
class 顧客の購入状況Test {

    private static final 顧客紐づけの実績 紐づけ = new 顧客紐づけの実績(10, 8, 10000, 9000);
    private static final Optional<記録の開始日> 開始日 =
            Optional.of(new 記録の開始日(java.time.LocalDate.of(2027, 1, 5)));

    @Test
    void 上位と十一位以下を足して_紐づけ済みの合計を答える() {
        顧客別の購入実績の一覧 上位 = new 顧客別の購入実績の一覧(List.of(
                new 顧客別の購入実績(new 顧客番号("CST000001"), 864, 1),
                new 顧客別の購入実績(new 顧客番号("CST000002"), 500, 2)));

        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, 上位, new 十一位以下の集計(2, 1728, 3), new 表の顧客の内訳(0, 0), 開始日);

        assertThat(状況.紐づけ済みの合計()).isEqualTo(new 紐づけ済みの合計(4, 3092, 6));
    }

    @Test
    void 十一位以下がなければ_上位だけの合計を答える() {
        顧客別の購入実績の一覧 上位 = new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(new 顧客番号("CST000001"), 864, 1)));

        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, 上位, new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0), 開始日);

        assertThat(状況.紐づけ済みの合計()).isEqualTo(new 紐づけ済みの合計(1, 864, 1));
    }

    @Test
    void 繰り返し購入の集計は_上位と十一位以下の人数を分母にする() {
        顧客別の購入実績の一覧 上位 = new 顧客別の購入実績の一覧(List.of(
                new 顧客別の購入実績(new 顧客番号("CST000001"), 864, 1),
                new 顧客別の購入実績(new 顧客番号("CST000002"), 500, 2)));

        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, 上位, new 十一位以下の集計(2, 1728, 3), new 表の顧客の内訳(3, 0), 開始日);

        assertThat(状況.繰り返し購入の集計()).isEqualTo(new 繰り返し購入の集計(3, 4));
        assertThat(状況.繰り返し購入の集計().割合()).contains(new BigDecimal("75.0"));
    }

    @Test
    void 顧客がいなければ_繰り返し購入の集計は空で_行を出さない() {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                開始日);

        assertThat(状況.繰り返し購入の集計().割合()).isEmpty();
    }

    @Test
    void 初めて購入した顧客の集計は_渡された人数を答える() {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(4, 400, 4), new 表の顧客の内訳(0, 4),
                開始日);

        assertThat(状況.初めて購入した顧客の集計()).isEqualTo(new 初めて購入した顧客の集計(4, 4));
    }

    @Test
    void 顧客がいなければ_合計は空で_行を出さない() {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                開始日);

        assertThat(状況.紐づけ済みの合計().あるか()).isFalse();
    }

    @Test
    void 紐づけ済みの人数を超える内訳では_作れない() {
        顧客別の購入実績の一覧 上位 = new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(new 顧客番号("CST000001"), 864, 1)));
        十一位以下の集計 以下 = new 十一位以下の集計(0, 0, 0);

        表の顧客の内訳 二回以上が多い = new 表の顧客の内訳(2, 0);
        表の顧客の内訳 初めてが多い = new 表の顧客の内訳(0, 2);

        assertThatThrownBy(() -> new 顧客の購入状況(紐づけ, 紐づけ, 上位, 以下, 二回以上が多い, 開始日))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new 顧客の購入状況(紐づけ, 紐づけ, 上位, 以下, 初めてが多い, 開始日))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 紐づけ済みの顧客がいるのに開始日がなければ_作れない() {
        顧客別の購入実績の一覧 上位 = new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(new 顧客番号("CST000001"), 864, 1)));
        十一位以下の集計 以下 = new 十一位以下の集計(0, 0, 0);
        表の顧客の内訳 内訳 = new 表の顧客の内訳(0, 1);
        Optional<記録の開始日> なし = Optional.empty();

        assertThatThrownBy(() -> new 顧客の購入状況(紐づけ, 紐づけ, 上位, 以下, 内訳, なし))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
