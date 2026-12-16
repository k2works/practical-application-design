package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.商品コード;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間に計上された、商品と単位ごとの売上の実績。数量・金額は赤伝を引いた後。区分は、あとで商品から引く。 */
@ValueObject
public record 売上の実績(商品コード 商品コード, String 商品名, String 単位, BigDecimal 数量, long 金額) {
}
