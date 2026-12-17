package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の条件;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 案内の対象を絞る条件（US-17）。購入した商品分類・最終購入からの期間・ギフト送付実績・来店回数を AND で結ぶ。
 * 全顧客を出さないよう、1 つ以上の指定を求める。
 */
@ValueObject
public record 案内抽出条件(String 商品分類コード, 最終購入からの期間 期間, ギフト実績の指定 ギフト実績, 来店回数の範囲 来店回数) {

    private static final String ギフトの分類 = "GIFT";

    public 案内抽出条件 {
        if (期間 == null || ギフト実績 == null || 来店回数 == null) {
            throw new 業務ルール違反("条件の指定が足りません");
        }
        if (指定の数(商品分類コード, 期間, ギフト実績, 来店回数) == 0) {
            throw new 業務ルール違反("条件を 1 つ以上指定してください");
        }
    }

    public static 案内抽出条件 of(String 商品分類コード, 最終購入からの期間 期間, ギフト実績の指定 ギフト実績,
            来店回数の範囲 来店回数) {
        String 分類 = Optional.ofNullable(商品分類コード).map(String::strip).filter(コード -> !コード.isEmpty()).orElse(null);
        return new 案内抽出条件(分類, 期間, ギフト実績, 来店回数);
    }

    /** 1 つも指定しない条件。作ると断られる（画面で、指定が無いときの案内を出すために使う）。 */
    public static 案内抽出条件 指定なし() {
        return new 案内抽出条件(null, 最終購入からの期間.問わない(), ギフト実績の指定.問わない, 来店回数の範囲.なし());
    }

    /** ギフトの実績を絞るときの商品分類（ギフトセット。IT10 Q26）。ギフトを問わないときは、展開する分類がない。 */
    public Optional<String> ギフトの商品分類() {
        return ギフト実績 == ギフト実績の指定.問わない ? Optional.empty() : Optional.of(ギフトの分類);
    }

    public int 指定の数() {
        return 指定の数(商品分類コード, 期間, ギフト実績, 来店回数);
    }

    /** 購買の記録を持つ側へ渡す条件。期間は基準日から日付の範囲にし、商品分類は展開した商品の一覧で渡す。 */
    public 購買の条件 購買の条件(LocalDate 基準日, 商品コードの一覧 買った商品, 商品コードの一覧 ギフトの商品) {
        return new 購買の条件(買った商品, 期間.範囲(基準日), ギフト実績, ギフトの商品, 来店回数);
    }

    private static int 指定の数(String 商品分類コード, 最終購入からの期間 期間, ギフト実績の指定 ギフト実績, 来店回数の範囲 来店回数) {
        return (int) Stream.of(商品分類コード != null, 期間.指定あり(), ギフト実績 != ギフト実績の指定.問わない, 来店回数.指定あり())
                .filter(指定 -> 指定).count();
    }
}
