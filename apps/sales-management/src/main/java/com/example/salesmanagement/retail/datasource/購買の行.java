package com.example.salesmanagement.retail.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 顧客の購買履歴の 1 行（明細）。 */
public record 購買の行(LocalDate 販売日, String 商品名, BigDecimal 数量, String 単位, long 金額, boolean 取消) {
}
