package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 在庫ロットの 1 行。入荷は、入荷番号で結ぶ。
 */
public record 在庫ロットの行(
        String 商品コード, String ロット番号, String 入荷番号, String 在庫区分, String 温度帯,
        String ロケーションコード, LocalDate 期限) {
}
