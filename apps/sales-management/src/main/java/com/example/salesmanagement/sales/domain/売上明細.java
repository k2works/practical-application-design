package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 売上の明細。
 */
@ValueObject
public record 売上明細(
        int 行番号, long 元の明細ID, 売上の品 品, int 数量, 税区分 税区分, BigDecimal 消費税率, 金額 消費税額) {

    public 金額 金額() {
        return 品.単価().掛ける(数量);
    }

    public 金額 税込金額() {
        return 税区分.税込(金額(), 消費税額);
    }
}
