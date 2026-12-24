package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 入荷データの 1 行。
 */
public record 入荷の行(
        String 入荷番号, String 仕入先コード, String 商品コード, LocalDate 入荷日,
        int 入荷数量, int 受入数量, String 受領区分, LocalDate 期限, String 理由) {
}
