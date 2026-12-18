package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の、顧客 1 人の購入実績（US-21）。購入金額は税込で、取消の赤伝を引いた値。購入回数は、通常の伝票の件数から赤伝の件数を引いた値。
 * 氏名は持たない。顧客番号から、顧客の氏名の窓口で引く（ADR-015）。
 */
@ValueObject
public record 顧客別の購入実績(顧客番号 顧客, long 購入金額, long 購入回数) {
}
