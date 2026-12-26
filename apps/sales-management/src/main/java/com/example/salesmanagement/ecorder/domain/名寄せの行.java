package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.ValueObject;

/** 名寄せの 1 行（追記のみ）。どの注文を、どの顧客に、統合したか・解除したか。 */
@ValueObject
public record 名寄せの行(EC注文番号 注文, 顧客番号 顧客, 名寄せの種類 種類) {
}
