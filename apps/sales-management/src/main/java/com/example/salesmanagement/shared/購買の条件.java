package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 購買履歴で顧客を絞る条件。案内の抽出（proposal）が、購買の記録を持つ retail に問い合わせるときに渡す。
 * 商品分類コードは、空なら指定しない（下位の分類を含む）。すべて AND で結ぶ。
 */
@ValueObject
public record 購買の条件(String 商品分類コード, 最終購入日の範囲 最終購入日, ギフト実績の指定 ギフト実績, 来店回数の範囲 来店回数) {
}
