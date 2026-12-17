package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の実績の集まり;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 案内の条件に合う顧客の候補を、購買の記録から取る。商品分類は、商品を持つ側の窓口で商品の一覧に展開してから、購買の記録を持つ側に
 * 問い合わせる（ADR-017）。ギフトの定義（Q26）も、ここだけが知っている。
 */
@Service
public class 購買の候補 {

    /** 分類に属する商品の数の上限。購買の側の SQL の IN の引数を、上限の内に収める。 */
    static final int 分類の商品の上限 = 1_000;

    /** ギフト実績の対象の商品分類。ギフトセット（IT10 Q26）。 */
    static final String ギフトの分類 = "GIFT";

    private final 分類の商品の照会 分類の商品;
    private final 購買の条件に合う顧客の照会 購買;
    private final Clock 時計;

    public 購買の候補(分類の商品の照会 分類の商品, 購買の条件に合う顧客の照会 購買, Clock 時計) {
        this.分類の商品 = 分類の商品;
        this.購買 = 購買;
        this.時計 = 時計;
    }

    /** 条件にすべて合う顧客と、その購買の実績（顧客番号の順）。 */
    public 購買の実績の集まり 候補(案内抽出条件 条件) {
        商品コードの一覧 買った商品 = 条件.商品分類コード() == null ? null : 展開する(条件.商品分類コード());
        商品コードの一覧 ギフトの商品 = 条件.ギフト実績() == ギフト実績の指定.問わない ? new 商品コードの一覧(List.of()) : 展開する(ギフトの分類);
        return 購買.照会する(条件.購買の条件(LocalDate.now(時計), 買った商品, ギフトの商品));
    }

    private 商品コードの一覧 展開する(String 分類コード) {
        商品コードの一覧 商品 = 分類の商品.商品(分類コード);
        if (商品.コード().size() > 分類の商品の上限) {
            throw new 業務ルール違反("分類の商品が多すぎます。分類を絞ってください");
        }
        return 商品;
    }
}
