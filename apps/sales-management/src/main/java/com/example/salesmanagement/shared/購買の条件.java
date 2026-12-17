package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 購買履歴で顧客を絞る条件。案内の抽出（proposal）が、購買の記録を持つ retail に問い合わせるときに渡す。
 * 商品は、分類ではなく商品コードの一覧で渡す（分類を展開するのは、商品を持つ product の窓口を使う proposal）。
 * 買った商品が null なら、商品は指定しない。ギフトの商品は、ギフト実績の指定が「問わない」なら空。すべて AND で結ぶ。
 */
@ValueObject
public record 購買の条件(商品コードの一覧 買った商品, 最終購入日の範囲 最終購入日, ギフト実績の指定 ギフト実績, 商品コードの一覧 ギフトの商品,
        来店回数の範囲 来店回数) {
}
