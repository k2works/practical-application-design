package com.example.salesmanagement.stock.datasource;

import java.time.LocalDateTime;

/**
 * 引当の明細 1 つ分の追記内容。ロットは、商品コードとロット番号で結ぶ。
 */
public record 引当の追記行(String 引当番号, String 商品コード, String ロット番号, int 数量, LocalDateTime 日時) {
}
