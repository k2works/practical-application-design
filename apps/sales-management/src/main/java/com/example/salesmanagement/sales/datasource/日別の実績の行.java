package com.example.salesmanagement.sales.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 売上日・商品・単位ごとの売上の実績の 1 行。 */
public record 日別の実績の行(LocalDate 売上日, String 商品コード, String 商品名, String 単位, BigDecimal 数量, long 金額) {
}
