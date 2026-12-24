package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 期限通知データに追記する 1 件（ロットは、商品コードとロット番号で指す）。
 */
public record 通知の追記行(String 商品コード, String ロット番号, String 状態, LocalDate 通知日) {
}
