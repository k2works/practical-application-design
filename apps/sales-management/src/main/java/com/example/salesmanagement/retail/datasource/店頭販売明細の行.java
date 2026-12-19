package com.example.salesmanagement.retail.datasource;

import java.math.BigDecimal;

/**
 * 店頭販売の明細の 1 行。
 */
public record 店頭販売明細の行(
        String 番号,
        int 行番号,
        String 商品コード,
        String 商品名,
        Integer 構成版,
        String 販売単位,
        int 数量,
        String 単位,
        long 単価,
        long 金額,
        String 税区分,
        BigDecimal 消費税率,
        long 消費税額) {
}
