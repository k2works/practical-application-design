package com.example.salesmanagement.sales.datasource;

import java.math.BigDecimal;

/**
 * 売上の明細の 1 行。
 */
public record 売上明細の行(
        String 番号,
        int 行番号,
        long 元の明細ID,
        String 商品コード,
        String 商品名,
        int 数量,
        String 単位,
        long 単価,
        long 金額,
        String 税区分,
        BigDecimal 消費税率,
        long 消費税額) {
}
