package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 完成入庫データの 1 行。
 */
public record 完成入庫の行(
        String 番号, String 商品コード, LocalDate 完成日, int 数量, LocalDate 期限, String 再送防止の識別子) {
}
