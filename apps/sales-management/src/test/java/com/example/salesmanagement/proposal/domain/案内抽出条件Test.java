package com.example.salesmanagement.proposal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の条件;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 案内の対象を絞る条件。購買履歴の 4 つの条件（商品分類・最終購入からの期間・ギフト・来店回数）を AND で結ぶ（US-17）。 */
class 案内抽出条件Test {

    private static final LocalDate 基準日 = LocalDate.of(2030, 6, 30);
    private static final 商品コードの一覧 商品なし = new 商品コードの一覧(List.of());

    @Test
    void 条件をひとつも指定しないときは断る() {
        assertThatThrownBy(案内抽出条件::指定なし)
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("条件を 1 つ以上");
    }

    @Test
    void ギフトの実績を指定したときだけ_ギフトの商品分類を答える() {
        案内抽出条件 ギフトあり = 案内抽出条件.of(null, 最終購入からの期間.問わない(), ギフト実績の指定.あり, 来店回数の範囲.なし());
        案内抽出条件 ギフトなし = 案内抽出条件.of("MEAT", 最終購入からの期間.問わない(), ギフト実績の指定.問わない, 来店回数の範囲.なし());

        assertThat(ギフトあり.ギフトの商品分類()).contains("GIFT");
        assertThat(ギフトなし.ギフトの商品分類()).isEmpty();
    }

    @Test
    void 商品分類だけでも作れ_空白は指定なしとして扱う() {
        案内抽出条件 条件 = 案内抽出条件.of(" MEAT ", 最終購入からの期間.問わない(), ギフト実績の指定.問わない,
                来店回数の範囲.なし());

        assertThat(条件.商品分類コード()).isEqualTo("MEAT");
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

        購買の条件 購買 = 条件.購買の条件(基準日, null, 商品なし);

        assertThat(購買.最終購入日().以前()).isEqualTo(LocalDate.of(2030, 4, 1));
        assertThat(購買.最終購入日().以降()).isNull();
    }

    @Test
    void 以内は_基準日からその日数さかのぼった日以降になる() {
        案内抽出条件 条件 = 案内抽出条件.of(null, 最終購入からの期間.以内(30), ギフト実績の指定.問わない,
                来店回数の範囲.なし());

        購買の条件 購買 = 条件.購買の条件(基準日, null, 商品なし);

        assertThat(購買.最終購入日().以降()).isEqualTo(LocalDate.of(2030, 5, 31));
        assertThat(購買.最終購入日().以前()).isNull();
    }

    @Test
    void ギフトと来店回数と展開した商品は購買の条件へそのまま渡る() {
        案内抽出条件 条件 = 案内抽出条件.of("GIFT", 最終購入からの期間.問わない(), ギフト実績の指定.あり,
                来店回数の範囲.of(2, 5));
        商品コードの一覧 買った = new 商品コードの一覧(List.of(new 商品コード("P1")));
        商品コードの一覧 ギフト = new 商品コードの一覧(List.of(new 商品コード("G1")));

        購買の条件 購買 = 条件.購買の条件(基準日, 買った, ギフト);

        assertThat(購買.買った商品()).isEqualTo(買った);
        assertThat(購買.ギフトの商品()).isEqualTo(ギフト);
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
        assertThat(最終購入からの期間.以上前(最終購入からの期間.日数の上限).日数()).isEqualTo(3650);
    }

    @Test
    void 来店回数の範囲は_最小が最大を超えない_負にならない() {
        assertThatThrownBy(() -> 来店回数の範囲.of(5, 2)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 来店回数の範囲.of(-1, null)).isInstanceOf(業務ルール違反.class);
        assertThat(来店回数の範囲.of(null, 3).最小()).isNull();
        assertThat(来店回数の範囲.なし().指定あり()).isFalse();
    }

    @Test
    void 最小と最大が同じ回数は_その回数だけを指す() {
        来店回数の範囲 ちょうど = 来店回数の範囲.of(3, 3);

        assertThat(ちょうど.指定あり()).isTrue();
        assertThat(ちょうど.最小()).isEqualTo(ちょうど.最大());
    }

    @Test
    void 来店回数の最小が0だけでは_絞り込みにならない() {
        // 購買のある顧客はすべて 1 回以上来ているので、0 回以上は全員に合う
        assertThat(来店回数の範囲.of(0, null).指定あり()).isFalse();
        assertThat(来店回数の範囲.of(0, 0).指定あり()).isTrue();
        assertThat(来店回数の範囲.of(1, null).指定あり()).isTrue();
        来店回数の範囲 ゼロ以上 = 来店回数の範囲.of(0, null);
        最終購入からの期間 問わない = 最終購入からの期間.問わない();
        assertThatThrownBy(() -> 案内抽出条件.of(null, 問わない, ギフト実績の指定.問わない, ゼロ以上))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("条件を 1 つ以上");
    }

    @Test
    void 期間の0日以上前だけでは_絞り込みにならない() {
        // 今日までの購買はすべて「0 日以上前」に合う
        assertThat(最終購入からの期間.以上前(0).指定あり()).isFalse();
        assertThat(最終購入からの期間.以上前(1).指定あり()).isTrue();
        assertThat(最終購入からの期間.以内(0).指定あり()).isTrue();
        最終購入からの期間 ゼロ日以上前 = 最終購入からの期間.以上前(0);
        来店回数の範囲 なし = 来店回数の範囲.なし();
        assertThatThrownBy(() -> 案内抽出条件.of(null, ゼロ日以上前, ギフト実績の指定.問わない, なし))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("条件を 1 つ以上");
    }

    @Test
    void 期間の日付は_基準日の日数前ちょうどを以内にも以上前にも含む() {
        LocalDate ちょうど = 基準日.minusDays(90);
        購買の条件 以内 = 案内抽出条件.of(null, 最終購入からの期間.以内(90), ギフト実績の指定.問わない, 来店回数の範囲.なし())
                .購買の条件(基準日, null, 商品なし);
        購買の条件 以上前 = 案内抽出条件.of(null, 最終購入からの期間.以上前(90), ギフト実績の指定.問わない, 来店回数の範囲.なし())
                .購買の条件(基準日, null, 商品なし);

        assertThat(以内.最終購入日().以降()).isEqualTo(ちょうど);
        assertThat(以上前.最終購入日().以前()).isEqualTo(ちょうど);
    }
}
