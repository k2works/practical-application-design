package com.example.salesmanagement.sales.datasource;

import java.math.BigDecimal;

/** 商品と単位ごとの売上の実績の 1 行。 */
public record 売上の実績の行(String 商品コード, String 商品名, String 単位, BigDecimal 数量, long 金額) {
}
