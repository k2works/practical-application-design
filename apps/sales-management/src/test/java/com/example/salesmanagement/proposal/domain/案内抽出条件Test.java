package com.example.salesmanagement.proposal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の条件;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 案内の対象を絞る条件。購買履歴の 4 つの条件（商品分類・最終購入からの期間・ギフト・来店回数）を AND で結ぶ（US-17）。 */
class 案内抽出条件Test {

    private static final LocalDate 基準日 = LocalDate.of(2030, 6, 30);

    @Test
    void 条件をひとつも指定しないときは断る() {
        assertThatThrownBy(案内抽出条件::指定なし)
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("条件を 1 つ以上");
    }

    @Test
    void 商品分類だけでも作れ_空白は指定なしとして扱う() {
        案内抽出条件 条件 = 案内抽出条件.of(" MEAT ", 最終購入からの期間.問わない(), ギフト実績の指定.問わない,
                来店回数の範囲.なし());

        assertThat(条件.購買の条件(基準日).商品分類コード()).isEqualTo("MEAT");
        assertThat(条件.指定の数()).isEqualTo(1);
        最終購入からの期間 問わない = 最終購入からの期間.問わない();
        来店回数の範囲 なし = 来店回数の範囲.なし();
        assertThatThrownBy(() -> 案内抽出条件.of("  ", 問わない, ギフト実績の指定.問わない, なし))
                .isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 以上前は_基準日からその日数さかのぼった日以前になる() {
        案内抽出条件 条件 = 案内抽出条件.of(null, 最終購入からの期間.以上前(90), ギフト実績の指定.問わない,
                来店回数の範囲.なし());

        購買の条件 購買 = 条件.購買の条件(基準日);

        assertThat(購買.最終購入日().以前()).isEqualTo(LocalDate.of(2030, 4, 1));
        assertThat(購買.最終購入日().以降()).isNull();
    }

    @Test
    void 以内は_基準日からその日数さかのぼった日以降になる() {
        案内抽出条件 条件 = 案内抽出条件.of(null, 最終購入からの期間.以内(30), ギフト実績の指定.問わない,
                来店回数の範囲.なし());

        購買の条件 購買 = 条件.購買の条件(基準日);

        assertThat(購買.最終購入日().以降()).isEqualTo(LocalDate.of(2030, 5, 31));
        assertThat(購買.最終購入日().以前()).isNull();
    }

    @Test
    void ギフトと来店回数は購買の条件へそのまま渡る() {
        案内抽出条件 条件 = 案内抽出条件.of("GIFT", 最終購入からの期間.問わない(), ギフト実績の指定.あり,
                来店回数の範囲.of(2, 5));

        購買の条件 購買 = 条件.購買の条件(基準日);

        assertThat(購買.ギフト実績()).isEqualTo(ギフト実績の指定.あり);
        assertThat(購買.来店回数().最小()).isEqualTo(2);
        assertThat(購買.来店回数().最大()).isEqualTo(5);
        assertThat(条件.指定の数()).isEqualTo(3);
    }

    @Test
    void 指定した条件の数を数える() {
        案内抽出条件 条件 = 案内抽出条件.of("MEAT", 最終購入からの期間.以内(30), ギフト実績の指定.なし,
                来店回数の範囲.of(1, null));

        assertThat(条件.指定の数()).isEqualTo(4);
    }

    @Test
    void 日数は0以上_上限以内にする() {
        assertThatThrownBy(() -> 最終購入からの期間.以内(-1)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 最終購入からの期間.以上前(最終購入からの期間.日数の上限 + 1))
                .isInstanceOf(業務ルール違反.class);
        assertThat(最終購入からの期間.以内(0).日数()).isZero();
    }

    @Test
    void 来店回数の範囲は_最小が最大を超えない_負にならない() {
        assertThatThrownBy(() -> 来店回数の範囲.of(5, 2)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 来店回数の範囲.of(-1, null)).isInstanceOf(業務ルール違反.class);
        assertThat(来店回数の範囲.of(null, 3).最小()).isNull();
        assertThat(来店回数の範囲.なし().指定あり()).isFalse();
    }
}
