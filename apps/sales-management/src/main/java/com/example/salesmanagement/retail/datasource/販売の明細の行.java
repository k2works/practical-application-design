package com.example.salesmanagement.retail.datasource;

import java.math.BigDecimal;

/** 販売の明細の 1 行。取り消す前の確認に出す。 */
public record 販売の明細の行(String 商品名, BigDecimal 数量, String 単位, long 金額) {
}
