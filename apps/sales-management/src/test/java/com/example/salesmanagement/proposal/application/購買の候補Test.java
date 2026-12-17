package com.example.salesmanagement.proposal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.購買の実績の集まり;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** 分類の商品の数の上限（境界値。T48）。 */
class 購買の候補Test {

    private static final Clock 時計 = Clock.fixed(Instant.parse("2030-04-01T00:00:00Z"), ZoneId.of("Asia/Tokyo"));
    private static final 案内抽出条件 条件 = 案内抽出条件.of("MEAT", 最終購入からの期間.問わない(), ギフト実績の指定.問わない,
            来店回数の範囲.なし());

    @Test
    void 分類の商品が上限ちょうどなら_購買に問い合わせる() {
        購買の候補 候補 = 候補(購買の候補.分類の商品の上限);

        assertThat(候補.候補(条件)).isNotNull();
    }

    @Test
    void 分類の商品が上限を1つ超えると_断る() {
        購買の候補 候補 = 候補(購買の候補.分類の商品の上限 + 1);

        assertThatThrownBy(() -> 候補.候補(条件))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("分類の商品が多すぎます");
    }

    private static 購買の候補 候補(int 商品の数) {
        分類の商品の照会 商品 = 分類 -> new 商品コードの一覧(IntStream.rangeClosed(1, 商品の数)
                .mapToObj(n -> new 商品コード("P%06d".formatted(n))).toList());
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 購買の実績の集まり.空();
        return new 購買の候補(商品, 購買, 時計);
    }
}
